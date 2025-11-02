package com.examenparcial2.cliente.ui.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;

import com.examenparcial2.cliente.R;
import com.examenparcial2.cliente.data.bd.AppBaseDatos;
import com.examenparcial2.cliente.data.entities.LogApp;
import com.examenparcial2.cliente.ui.adapters.LogsAdapter;

import java.util.List;

public class VerLogsActivity extends AppCompatActivity {

    private RecyclerView recyclerLogs;
    private LogsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ver_logs);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recyclerLogs = findViewById(R.id.recyclerLogs);
        recyclerLogs.setLayoutManager(new LinearLayoutManager(this));

        cargarLogs();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void cargarLogs() {
        // Ejecutar en un hilo secundario
        new Thread(() -> {
            AppBaseDatos db = AppBaseDatos.obtenerInstancia(this);
            List<LogApp> logs = db.logAppDao().obtenerTodos();

            runOnUiThread(() -> {
                if (logs.isEmpty()) {
                    TextView tvVacio = findViewById(R.id.tvLogsVacios);
                    tvVacio.setText("No hay logs registrados.");
                } else {
                    adapter = new LogsAdapter(logs);
                    recyclerLogs.setAdapter(adapter);
                }
            });
        }).start();
    }
}
