package com.smartbooking.app.model;

public class RespuestaSimple {
    private boolean ok;
    private String mensaje;
    private String error;

    public boolean isOk() { return ok; }
    public String getMensaje() { return mensaje; }
    public String getError() { return error; }
}
