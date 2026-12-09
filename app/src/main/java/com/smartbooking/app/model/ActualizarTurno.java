package com.smartbooking.app.model;

/**
 * Cuerpo para PATCH /api/v2/turnos/{id}/.
 * Los campos que quedan en null no se envian (Gson los omite).
 */
public class ActualizarTurno {
    private Integer servicio;
    private Integer profesional;
    private String fecha;
    private String hora;
    private String motivo;
    private String estado;

    public static ActualizarTurno reprogramar(String fecha, String hora) {
        ActualizarTurno a = new ActualizarTurno();
        a.fecha = fecha;
        a.hora = hora;
        return a;
    }

    public static ActualizarTurno estado(String estado) {
        ActualizarTurno a = new ActualizarTurno();
        a.estado = estado;
        return a;
    }

    public static ActualizarTurno profesional(Integer profesional) {
        ActualizarTurno a = new ActualizarTurno();
        a.profesional = profesional;
        return a;
    }
}
