package com.examenparcial2.cliente.data.bd;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.examenparcial2.cliente.data.entities.LogApp;

@Database(entities = {LogApp.class}, version = 1, exportSchema = false)
public abstract class AppBaseDatos extends RoomDatabase {

    public abstract LogAppDao logAppDao();

    private static volatile AppBaseDatos INSTANCIA;

    public static AppBaseDatos obtenerInstancia(final Context context) {
        if (INSTANCIA == null) {
            synchronized (AppBaseDatos.class) {
                if (INSTANCIA == null) {
                    INSTANCIA = Room.databaseBuilder(context.getApplicationContext(),
                                    AppBaseDatos.class, "cliente_app_bd")
                            .build();
                }
            }
        }
        return INSTANCIA;
    }
}
