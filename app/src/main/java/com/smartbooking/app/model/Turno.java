package com.smartbooking.app.model;

public class Turno {
    private int id;
    private Integer servicio;
    private String servicio_nombre;
    private Integer profesional;
    private String profesional_nombre;
    private Integer usuario;
    private String cliente;
    private String fecha;
    private String hora;
    private int duracion_min;
    private String motivo;
    private String estado;

    public int getId() { return id; }
    public Integer getServicio() { return servicio; }
    public String getServicioNombre() { return servicio_nombre; }
    public Integer getProfesional() { return profesional; }
    public String getProfesionalNombre() { return profesional_nombre; }
    public Integer getUsuario() { return usuario; }
    public String getCliente() { return cliente; }
    public String getFecha() { return fecha; }
    public String getHora() { return hora; }
    public int getDuracionMin() { return duracion_min; }
    public String getMotivo() { return motivo; }
    public String getEstado() { return estado; }

    public boolean estaPendiente() { return "pendiente".equals(estado); }
    public boolean estaConfirmado() { return "confirmado".equals(estado); }
    public boolean estaCancelado() { return "cancelado".equals(estado); }
    public boolean estaCompletado() { return "completado".equals(estado); }
}

