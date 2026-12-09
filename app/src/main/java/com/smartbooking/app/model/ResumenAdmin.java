package com.smartbooking.app.model;

public class ResumenAdmin {
    private int pendientes;
    private int confirmados;
    private int completados;
    private int cancelados;
    private int hoy;
    private int profesionales_activos;
    private int servicios_activos;

    public int getPendientes() { return pendientes; }
    public int getConfirmados() { return confirmados; }
    public int getCompletados() { return completados; }
    public int getCancelados() { return cancelados; }
    public int getHoy() { return hoy; }
    public int getProfesionalesActivos() { return profesionales_activos; }
    public int getServiciosActivos() { return servicios_activos; }
}
