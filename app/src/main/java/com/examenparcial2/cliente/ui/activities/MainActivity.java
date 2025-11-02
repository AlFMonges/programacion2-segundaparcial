package com.examenparcial2.cliente.ui.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import com.examenparcial2.cliente.R;

public class MainActivity extends AppCompatActivity {

    private Button btnFormularioCliente;
    private Button btnCargaArchivos;
    private Button btnVerLogs;
    private Button btnSalir;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnFormularioCliente = findViewById(R.id.btnFormularioCliente);
        btnCargaArchivos = findViewById(R.id.btnCargaArchivos);
        btnVerLogs = findViewById(R.id.btnVerLogs);
        btnSalir = findViewById(R.id.btnSalir);

        btnFormularioCliente.setOnClickListener(v -> {
            Intent intent = new Intent(this, FormularioClienteActivity.class);
            startActivity(intent);
        });

        btnCargaArchivos.setOnClickListener(v -> {
            Intent intent = new Intent(this, CargaArchivosActivity.class);
            startActivity(intent);
        });

        btnVerLogs.setOnClickListener(v -> {
            Intent intent = new Intent(this, VerLogsActivity.class);
            startActivity(intent);
        });

        btnSalir.setOnClickListener(v -> {
            // Cierra la app por completo
            finishAffinity();
        });
    }
}
