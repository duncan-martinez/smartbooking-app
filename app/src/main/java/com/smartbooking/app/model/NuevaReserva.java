package com.smartbooking.app.model;

public class NuevaReserva {
    private String fecha;
    private String hora_inicio;
    private String hora_fin;
    private String motivo;

    public NuevaReserva(String fecha, String horaInicio, String horaFin, String motivo) {
        this.fecha = fecha;
        this.hora_inicio = horaInicio;
        this.hora_fin = horaFin;
        this.motivo = motivo;
    }
}
