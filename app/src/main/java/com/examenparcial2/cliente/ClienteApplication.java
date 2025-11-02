package com.examenparcial2.cliente;

import android.app.Application;
import androidx.work.Constraints;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import com.examenparcial2.cliente.network.EnvioLogsWorker;

import java.util.concurrent.TimeUnit;

public class ClienteApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        programarTareaEnvioLogs();
    }

    private void programarTareaEnvioLogs() {
        // Restricciones: solo se ejecuta si hay conexión a internet
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        // Tarea periódica cada 5 minutos
        PeriodicWorkRequest envioLogsWorkRequest = new PeriodicWorkRequest.Builder(
                EnvioLogsWorker.class, 5, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build();

        WorkManager.getInstance(this).enqueue(envioLogsWorkRequest);
    }
}
