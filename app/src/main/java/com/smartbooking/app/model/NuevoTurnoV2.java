package com.smartbooking.app.model;

/** Cuerpo para POST /api/v2/turnos/. El cliente se toma del token. */
public class NuevoTurnoV2 {
    private Integer servicio;
    private String fecha;
    private String hora;
    private String motivo;

    public NuevoTurnoV2(Integer servicio, String fecha, String hora, String motivo) {
        this.servicio = servicio;
        this.fecha = fecha;
        this.hora = hora;
        this.motivo = motivo;
    }
}
