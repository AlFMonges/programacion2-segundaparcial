package com.examenparcial2.cliente.network;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.examenparcial2.cliente.data.bd.AppBaseDatos;
import com.examenparcial2.cliente.data.entities.LogApp;
import com.google.gson.Gson;

import java.util.List;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Response;

public class EnvioLogsWorker extends Worker {

    public EnvioLogsWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        try {
            AppBaseDatos db = AppBaseDatos.obtenerInstancia(getApplicationContext());
            List<LogApp> logs = db.logAppDao().obtenerTodos();

            if (logs != null && !logs.isEmpty()) {
                ApiCliente api = RetrofitInstancia.obtenerRetrofit().create(ApiCliente.class);
                Gson gson = new Gson();
                String jsonLogs = gson.toJson(logs);

                RequestBody body = RequestBody.create(jsonLogs, MediaType.parse("application/json"));
                String urlWebhook = "https://webhook.site/bb99e063-ab56-4359-bb2c-8d10ec01a227"; // Usar un endpoint diferente para logs

                Response<ResponseBody> response = api.enviarLogs(urlWebhook, body).execute();

                if (response.isSuccessful()) {
                    db.logAppDao().eliminarTodos();
                    return Result.success();
                } else {
                    return Result.retry();
                }
            }
            return Result.success(); // No hay logs para enviar

        } catch (Exception e) {
            e.printStackTrace();
            return Result.failure();
        }
    }
}
