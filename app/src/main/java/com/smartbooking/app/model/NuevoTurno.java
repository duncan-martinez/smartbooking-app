package com.smartbooking.app.model;

/** Cuerpo de POST /api/v2/turnos/ (el cliente lo crea a partir del servicio). */
public class NuevoTurno {
    private int servicio;
    private String fecha;
    private String hora;
    private String motivo;

    public NuevoTurno(int servicio, String fecha, String hora, String motivo) {
        this.servicio = servicio;
        this.fecha = fecha;
        this.hora = hora;
        this.motivo = motivo;
    }
}
