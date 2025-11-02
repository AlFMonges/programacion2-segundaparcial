package com.examenparcial2.cliente.data.repository;

import android.content.Context;
import com.examenparcial2.cliente.data.bd.AppBaseDatos;
import com.examenparcial2.cliente.data.entities.LogApp;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class LogAppRepository {

    private final AppBaseDatos db;

    public LogAppRepository(Context context) {
        this.db = AppBaseDatos.obtenerInstancia(context);
    }

    public void insertarLog(String descripcionError, String claseOrigen) {
        new Thread(() -> {
            String fechaHora = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault()).format(new Date());
            LogApp log = new LogApp(fechaHora, descripcionError, claseOrigen);
            db.logAppDao().insertar(log);
        }).start();
    }
}
