package com.examenparcial2.cliente.models;

public class Cliente {
    private String ci;
    private String nombreCompleto;
    private String direccion;
    private String telefono;

    public Cliente(String ci, String nombreCompleto, String direccion, String telefono) {
        this.ci = ci;
        this.nombreCompleto = nombreCompleto;
        this.direccion = direccion;
        this.telefono = telefono;
    }

    // getters y setters
    public String getCi() { return ci; }
    public void setCi(String ci) { this.ci = ci; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
}

