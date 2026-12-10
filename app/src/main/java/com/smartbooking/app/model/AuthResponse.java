package com.smartbooking.app.model;

public class AuthResponse {
    private String access;
    private String refresh;
    private Usuario user;

    public String getAccess() { return access; }
    public String getRefresh() { return refresh; }
    public Usuario getUsuario() { return user; }
}
