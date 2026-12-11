package com.smartbooking.app.model;

/** Turno de un servicio devuelto por /api/v2/turnos/ y /api/v2/mis-turnos/. */
public class Turno {
    private int id;
    private int servicio;
    private String servicio_nombre;
    private int duracion_min;
    private Integer profesional;
    private String profesional_nombre;
    private String cliente;
    private String fecha;
    private String hora;
    private String motivo;
    private String estado;

    public Turno() {
    }

    public int getId() { return id; }

    public int getServicio() { return servicio; }

    public String getServicioNombre() { return servicio_nombre; }

    public int getDuracionMin() { return duracion_min; }

    public Integer getProfesional() { return profesional; }

    public String getProfesionalNombre() { return profesional_nombre; }

    public String getCliente() { return cliente; }

    public String getFecha() { return fecha; }

    public String getHora() { return hora; }

    public String getMotivo() { return motivo; }

    public String getEstado() { return estado; }

    public boolean estaPendiente() {
        return "pendiente".equals(estado);
    }

    public boolean estaCerrado() {
        return "cancelado".equals(estado) || "completado".equals(estado);
    }
}
