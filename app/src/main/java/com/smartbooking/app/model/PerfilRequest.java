package com.smartbooking.app.model;

public class PerfilRequest {
    private String nombre;
    private String email;
    private String telefono;

    public PerfilRequest(String nombre, String email, String telefono) {
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
    }
}
