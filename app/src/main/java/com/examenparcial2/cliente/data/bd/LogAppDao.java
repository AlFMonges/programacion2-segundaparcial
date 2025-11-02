package com.examenparcial2.cliente.data.bd;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.examenparcial2.cliente.data.entities.LogApp;

import java.util.List;

@Dao
public interface LogAppDao {

    @Insert
    void insertar(LogApp logApp);

    @Query("SELECT * FROM logs_app")
    List<LogApp> obtenerTodos();

    @Query("DELETE FROM logs_app")
    void eliminarTodos();
}
