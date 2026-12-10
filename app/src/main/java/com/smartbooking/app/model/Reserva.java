package com.smartbooking.app.model;

public class Reserva {
    private int id;
    private int usuario;
    private String usuario_username;
    private String usuario_nombre;
    private Integer sala;
    private String sala_nombre;
    private String fecha;
    private String hora_inicio;
    private String hora_fin;
    private String motivo;
    private String estado;
    private String creado;
    private String actualizado;

    public int getId() { return id; }
    public int getUsuario() { return usuario; }
    public String getUsuarioUsername() { return usuario_username; }
    public String getUsuarioNombre() { return usuario_nombre; }
    public Integer getSala() { return sala; }
    public String getSalaNombre() { return sala_nombre; }
    public String getFecha() { return fecha; }
    public String getHoraInicio() { return hora_inicio; }
    public String getHoraFin() { return hora_fin; }
    public String getMotivo() { return motivo; }
    public String getEstado() { return estado; }
    public String getCreado() { return creado; }
    public String getActualizado() { return actualizado; }

    public boolean estaPendiente() { return "pendiente".equals(estado); }
    public boolean estaConfirmada() { return "confirmado".equals(estado); }
    public boolean estaCancelada() { return "cancelada".equals(estado); }
    public boolean estaCompletada() { return "completada".equals(estado); }
    public boolean estaCerrada() { return estaCancelada() || estaCompletada(); }
}
