package com.smartbooking.app.model;

import com.google.gson.annotations.SerializedName;

/** Cuerpo que se envia al backend para crear un turno (POST /api/turnos/). */
public class NuevoTurno {
    private String cliente;
    private String fecha;   // YYYY-MM-DD
    private String hora;    // HH:MM
    private Integer servicio;
    private String motivo;

    public NuevoTurno(String cliente, String fecha, String hora, Integer servicio, String motivo) {
        this.cliente = cliente;
        this.fecha = fecha;
        this.hora = hora;
        this.servicio = servicio;
        this.motivo = motivo;
    }

    public String getCliente() { return cliente; }
    public String getFecha() { return fecha; }
    public String getHora() { return hora; }
    public Integer getServicio() { return servicio; }
    public String getMotivo() { return motivo; }
}
