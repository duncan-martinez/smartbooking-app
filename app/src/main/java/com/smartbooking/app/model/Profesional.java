package com.smartbooking.app.model;

public class Profesional {
    private int id;
    private String nombre;
    private String especialidad;
    private boolean activo;

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getEspecialidad() { return especialidad; }
    public boolean isActivo() { return activo; }

    @Override
    public String toString() {
        if (especialidad == null || especialidad.isEmpty()) {
            return nombre;
        }
        return nombre + " - " + especialidad;
    }
}
