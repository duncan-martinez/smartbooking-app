package com.smartbooking.app.model;

/** Cambios que el cliente puede hacer sobre un turno (fecha y hora). */
public class ActualizarTurno {
    private String fecha;
    private String hora;
    private String motivo;

    public static ActualizarTurno reprogramar(String fecha, String hora) {
        ActualizarTurno cambios = new ActualizarTurno();
        cambios.fecha = fecha;
        cambios.hora = hora;
        return cambios;
    }

    public static ActualizarTurno motivo(String motivo) {
        ActualizarTurno cambios = new ActualizarTurno();
        cambios.motivo = motivo;
        return cambios;
    }
}
