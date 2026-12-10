package com.smartbooking.app.model;

public class Usuario {
    private int id;
    private String username;
    private String nombre;
    private String email;
    private String telefono;
    private String rol;
    private boolean es_admin;
    private boolean is_active;

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getNombre() { return nombre; }
    public String getEmail() { return email; }
    public String getTelefono() { return telefono; }
    public String getRol() { return rol; }
    public boolean isAdmin() { return es_admin || "admin".equals(rol); }
    public boolean isActivo() { return is_active; }
}
