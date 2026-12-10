package com.smartbooking.app.model;

/** Campos nulos se omiten al serializar con Gson. */
public class ActualizarReserva {
    private String fecha;
    private String hora_inicio;
    private String hora_fin;
    private String motivo;
    private String estado;

    public static ActualizarReserva reprogramar(String fecha, String inicio, String fin) {
        ActualizarReserva a = new ActualizarReserva();
        a.fecha = fecha;
        a.hora_inicio = inicio;
        a.hora_fin = fin;
        return a;
    }

    public static ActualizarReserva estado(String estado) {
        ActualizarReserva a = new ActualizarReserva();
        a.estado = estado;
        return a;
    }

    public static ActualizarReserva motivo(String motivo) {
        ActualizarReserva a = new ActualizarReserva();
        a.motivo = motivo;
        return a;
    }
}
