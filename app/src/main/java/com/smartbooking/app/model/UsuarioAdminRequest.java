package com.smartbooking.app.model;

public class UsuarioAdminRequest {
    private String nombre;
    private String email;
    private String telefono;
    private String rol;
    private Boolean is_active;

    public static UsuarioAdminRequest activo(boolean activo) {
        UsuarioAdminRequest r = new UsuarioAdminRequest();
        r.is_active = activo;
        return r;
    }

    public static UsuarioAdminRequest rol(String rol) {
        UsuarioAdminRequest r = new UsuarioAdminRequest();
        r.rol = rol;
        return r;
    }
}
