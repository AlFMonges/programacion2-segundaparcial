package com.examenparcial2.cliente.ui.activities;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.examenparcial2.cliente.R;
import com.examenparcial2.cliente.data.repository.LogAppRepository;
import com.examenparcial2.cliente.models.Cliente;
import com.examenparcial2.cliente.network.ApiCliente;
import com.examenparcial2.cliente.network.RetrofitInstancia;
import com.examenparcial2.cliente.utilities.ConvertidorImagen;
import com.examenparcial2.cliente.utilities.NetworkUtils;
import com.google.gson.Gson;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FormularioClienteActivity extends AppCompatActivity {

    private EditText etCi, etNombreCompleto, etDireccion, etTelefono;
    private ImageView imgFoto1, imgFoto2, imgFoto3;
    private Button btnCapturar1, btnCapturar2, btnCapturar3, btnEnviar;

    private File fotoCasa1File, fotoCasa2File, fotoCasa3File;
    private Uri fotoUriActual;
    private int fotoActualReq;

    private ApiCliente apiCliente;
    private LogAppRepository logAppRepository;

    private final ActivityResultLauncher<String> requestPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    abrirCamara(fotoActualReq);
                } else {
                    Toast.makeText(this, "El permiso de cámara es necesario", Toast.LENGTH_LONG).show();
                }
            });

    private final ActivityResultLauncher<Uri> takePictureLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicture(),
            success -> {
                if (success) {
                    ImageView imageView = null;
                    if (fotoActualReq == 1) imageView = imgFoto1;
                    else if (fotoActualReq == 2) imageView = imgFoto2;
                    else if (fotoActualReq == 3) imageView = imgFoto3;

                    if (imageView != null) {
                        imageView.setImageURI(fotoUriActual);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formulario_cliente);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etCi = findViewById(R.id.et_ci);
        etNombreCompleto = findViewById(R.id.et_nombre_completo);
        etDireccion = findViewById(R.id.et_direccion);
        etTelefono = findViewById(R.id.et_telefono);

        imgFoto1 = findViewById(R.id.img_foto1);
        imgFoto2 = findViewById(R.id.img_foto2);
        imgFoto3 = findViewById(R.id.img_foto3);

        btnCapturar1 = findViewById(R.id.btn_capturar_foto1);
        btnCapturar2 = findViewById(R.id.btn_capturar_foto2);
        btnCapturar3 = findViewById(R.id.btn_capturar_foto3);
        btnEnviar = findViewById(R.id.btn_enviar);

        apiCliente = RetrofitInstancia.obtenerRetrofit().create(ApiCliente.class);
        logAppRepository = new LogAppRepository(this);

        btnCapturar1.setOnClickListener(v -> verificarPermisosYCapturar(1));
        btnCapturar2.setOnClickListener(v -> verificarPermisosYCapturar(2));
        btnCapturar3.setOnClickListener(v -> verificarPermisosYCapturar(3));

        btnEnviar.setOnClickListener(v -> {
            try {
                enviarFormulario();
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Error preparando envio: " + e.getMessage(), Toast.LENGTH_LONG).show();
                logAppRepository.insertarLog(e.getMessage(), e.getClass().getSimpleName());
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void verificarPermisosYCapturar(int requestCode) {
        this.fotoActualReq = requestCode;
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            abrirCamara(requestCode);
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void abrirCamara(int requestCode) {
        try {
            File fotoFile = crearArchivoImagen();
            if (fotoFile != null) {
                if (requestCode == 1) fotoCasa1File = fotoFile;
                else if (requestCode == 2) fotoCasa2File = fotoFile;
                else if (requestCode == 3) fotoCasa3File = fotoFile;

                fotoUriActual = FileProvider.getUriForFile(this, "com.examenparcial2.clienteapp.fileprovider", fotoFile);
                takePictureLauncher.launch(fotoUriActual);
            }
        } catch (IOException ex) {
            ex.printStackTrace();
            Toast.makeText(this, "Error creando archivo imagen: " + ex.getMessage(), Toast.LENGTH_LONG).show();
            logAppRepository.insertarLog(ex.getMessage(), "abrirCamara_IOException");
        } catch (ActivityNotFoundException ex) {
            Toast.makeText(this, "No se encontró una aplicación de cámara.", Toast.LENGTH_LONG).show();
            logAppRepository.insertarLog("ActivityNotFoundException: No se encontró app de cámara", "abrirCamara");
        }
    }

    private File crearArchivoImagen() throws IOException {
        String timeStamp = new SimpleDateFormat("ddMMyyyy_HHmmss").format(new Date());
        String nombreArchivo = "JPEG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        return File.createTempFile(nombreArchivo, ".jpg", storageDir);
    }

    private void enviarFormulario() throws Exception {
        if (!NetworkUtils.hayConexion(this)) {
            Toast.makeText(this, "No hay conexión a internet", Toast.LENGTH_LONG).show();
            return;
        }

        String ci = etCi.getText().toString().trim();
        String nombre = etNombreCompleto.getText().toString().trim();
        String direccion = etDireccion.getText().toString().trim();
        String telefono = etTelefono.getText().toString().trim();

        if (ci.isEmpty() || nombre.isEmpty() || direccion.isEmpty() || telefono.isEmpty()) {
            Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_LONG).show();
            return;
        }

        if (!TextUtils.isDigitsOnly(ci)) {
            Toast.makeText(this, "Número de cédula no válido", Toast.LENGTH_LONG).show();
            return;
        }

        if (!TextUtils.isDigitsOnly(telefono)) {
            Toast.makeText(this, "Número de celular no válido", Toast.LENGTH_LONG).show();
            return;
        }

        if (fotoCasa1File == null || fotoCasa2File == null || fotoCasa3File == null) {
            Toast.makeText(this, "Se necesitan las 3 fotos", Toast.LENGTH_LONG).show();
            return;
        }

        Cliente cliente = new Cliente(ci, nombre, direccion, telefono);
        Gson gson = new Gson();
        String jsonDatos = gson.toJson(cliente);

        RequestBody datosRequestBody = RequestBody.create(jsonDatos, MediaType.parse("application/json"));

        MultipartBody.Part parteFoto1 = ConvertidorImagen.archivoAUpload("fotoCasa1", fotoCasa1File);
        MultipartBody.Part parteFoto2 = ConvertidorImagen.archivoAUpload("fotoCasa2", fotoCasa2File);
        MultipartBody.Part parteFoto3 = ConvertidorImagen.archivoAUpload("fotoCasa3", fotoCasa3File);

        String urlWebhook = "https://webhook.site/bb99e063-ab56-4359-bb2c-8d10ec01a227";
        Call<ResponseBody> llamada = apiCliente.enviarFormulario(urlWebhook, datosRequestBody, parteFoto1, parteFoto2, parteFoto3);

        llamada.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(FormularioClienteActivity.this, "Formulario enviado exitosamente", Toast.LENGTH_LONG).show();
                } else {
                    String errorMsg = "Error envío: " + response.code();
                    if (response.code() == 413) {
                        errorMsg = "Los archivos son demasiado grandes.";
                    }
                    Toast.makeText(FormularioClienteActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                    logAppRepository.insertarLog(errorMsg, "FormularioClienteActivity_onResponse");
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                Toast.makeText(FormularioClienteActivity.this, "Fallo en la petición: " + t.getMessage(), Toast.LENGTH_LONG).show();
                logAppRepository.insertarLog(t.getMessage(), t.getClass().getSimpleName());
            }
        });
    }
}
