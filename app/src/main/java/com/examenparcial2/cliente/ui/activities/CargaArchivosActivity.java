package com.examenparcial2.cliente.ui.activities;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.examenparcial2.cliente.R;
import com.examenparcial2.cliente.data.repository.LogAppRepository;
import com.examenparcial2.cliente.network.ApiCliente;
import com.examenparcial2.cliente.network.RetrofitInstancia;
import com.examenparcial2.cliente.utilities.CompresorArchivos;
import com.examenparcial2.cliente.utilities.NetworkUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CargaArchivosActivity extends AppCompatActivity {

    private static final int SELECCIONAR_ARCHIVOS_REQ = 101;

    private EditText etCiArchivos;
    private Button btnSeleccionarArchivos, btnEnviarArchivos;
    private TextView tvCantidadArchivos;

    private List<String> rutasArchivosSeleccionados = new ArrayList<>();
    private LogAppRepository logAppRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_carga_archivos);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etCiArchivos = findViewById(R.id.et_ci_archivos);
        btnSeleccionarArchivos = findViewById(R.id.btn_seleccionar_archivos);
        btnEnviarArchivos = findViewById(R.id.btn_enviar_archivos);
        tvCantidadArchivos = findViewById(R.id.tv_cantidad_archivos);

        logAppRepository = new LogAppRepository(this);

        btnSeleccionarArchivos.setOnClickListener(v -> abrirSelectorArchivos());
        btnEnviarArchivos.setOnClickListener(v -> {
            try {
                enviarArchivos();
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Error al enviar: " + e.getMessage(), Toast.LENGTH_LONG).show();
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

    private void abrirSelectorArchivos() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        startActivityForResult(intent, SELECCIONAR_ARCHIVOS_REQ);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SELECCIONAR_ARCHIVOS_REQ && resultCode == RESULT_OK && data != null) {
            rutasArchivosSeleccionados.clear();
            if (data.getClipData() != null) { // Múltiples archivos seleccionados
                for (int i = 0; i < data.getClipData().getItemCount(); i++) {
                    Uri uri = data.getClipData().getItemAt(i).getUri();
                    String path = obtenerRutaRealDeURI(uri);
                    if (path != null) {
                        rutasArchivosSeleccionados.add(path);
                    }
                }
            } else if (data.getData() != null) { // Un solo archivo seleccionado
                Uri uri = data.getData();
                String path = obtenerRutaRealDeURI(uri);
                if (path != null) {
                    rutasArchivosSeleccionados.add(path);
                }
            }
            tvCantidadArchivos.setText("Archivos seleccionados: " + rutasArchivosSeleccionados.size());
        }
    }

    private void enviarArchivos() throws Exception {
        if (!NetworkUtils.hayConexion(this)) {
            Toast.makeText(this, "No hay conexión a internet", Toast.LENGTH_LONG).show();
            return;
        }

        String ci = etCiArchivos.getText().toString().trim();
        if (ci.isEmpty() || rutasArchivosSeleccionados.isEmpty()) {
            Toast.makeText(this, "CI y archivos son requeridos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!TextUtils.isDigitsOnly(ci)) {
            Toast.makeText(this, "Número de cédula no válido", Toast.LENGTH_LONG).show();
            return;
        }

        String rutaZip = getCacheDir() + "/archivos_cliente.zip";
        File archivoZip = CompresorArchivos.comprimir(rutaZip, rutasArchivosSeleccionados);

        ApiCliente api = RetrofitInstancia.obtenerRetrofit().create(ApiCliente.class);

        RequestBody ciBody = RequestBody.create(ci, MediaType.parse("text/plain"));
        RequestBody archivoBody = RequestBody.create(archivoZip, MediaType.parse("application/zip"));
        MultipartBody.Part archivoPart = MultipartBody.Part.createFormData("archivos", archivoZip.getName(), archivoBody);

        String urlWebhook = "https://webhook.site/bb99e063-ab56-4359-bb2c-8d10ec01a227";
        Call<ResponseBody> call = api.enviarArchivos(urlWebhook, ciBody, archivoPart);

        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(CargaArchivosActivity.this, "Archivos enviados correctamente", Toast.LENGTH_SHORT).show();
                } else {
                    String errorMsg = "Error: " + response.code();
                    if (response.code() == 413) {
                        errorMsg = "El archivo es demasiado grande  para enviar.";
                    }
                    Toast.makeText(CargaArchivosActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                    logAppRepository.insertarLog(errorMsg, "CargaArchivosActivity_onResponse");
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                Toast.makeText(CargaArchivosActivity.this, "Fallo en la petición: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                logAppRepository.insertarLog(t.getMessage(), t.getClass().getSimpleName());
            }
        });
    }

    private String obtenerRutaRealDeURI(Uri uri) {
        File file = new File(getCacheDir(), obtenerNombreDeURI(uri));
        try (InputStream inputStream = getContentResolver().openInputStream(uri);
             FileOutputStream outputStream = new FileOutputStream(file)) {

            byte[] buffer = new byte[1024];
            int len;
            while ((len = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, len);
            }
            return file.getAbsolutePath();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private String obtenerNombreDeURI(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    result = cursor.getString(cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME));
                }
            }
        }
        if (result == null) {
            result = uri.getPath();
            int cut = result.lastIndexOf('/');
            if (cut != -1) {
                result = result.substring(cut + 1);
            }
        }
        return result;
    }
}
