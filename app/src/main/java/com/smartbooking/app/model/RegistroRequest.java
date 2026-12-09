package com.smartbooking.app.model;

public class RegistroRequest {
    private String username;
    private String password;
    private String nombre;
    private String telefono;

    public RegistroRequest(String username, String password, String nombre, String telefono) {
        this.username = username;
        this.password = password;
        this.nombre = nombre;
        this.telefono = telefono;
    }
}
