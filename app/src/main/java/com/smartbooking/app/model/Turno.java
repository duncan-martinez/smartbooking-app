package com.smartbooking.app.model;

public class Turno {
    private int id;
    private Integer servicio;
    private String servicio_nombre;
    private String cliente;
    private String fecha;
    private String hora;
    private String motivo;
    private String estado;

    public int getId() { return id; }
    public Integer getServicio() { return servicio; }
    public String getServicioNombre() { return servicio_nombre; }
    public String getCliente() { return cliente; }
    public String getFecha() { return fecha; }
    public String getHora() { return hora; }
    public String getMotivo() { return motivo; }
    public String getEstado() { return estado; }
}
