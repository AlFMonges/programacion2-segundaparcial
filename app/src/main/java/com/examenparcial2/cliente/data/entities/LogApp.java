package com.examenparcial2.cliente.data.entities;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "logs_app")
public class LogApp {

    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "fechaHora")
    public String fechaHora;

    @ColumnInfo(name = "descripcionError")
    public String descripcionError;

    @ColumnInfo(name = "claseOrigen")
    public String claseOrigen;

    // Constructor
    public LogApp(String fechaHora, String descripcionError, String claseOrigen) {
        this.fechaHora = fechaHora;
        this.descripcionError = descripcionError;
        this.claseOrigen = claseOrigen;
    }
}