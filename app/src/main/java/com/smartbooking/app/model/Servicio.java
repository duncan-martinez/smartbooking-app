package com.smartbooking.app.model;

public class Servicio {
    private int id;
    private String nombre;
    private String descripcion;
    private int duracion_min;
    private double precio;

    public Servicio() {
    }

    public Servicio(int id, String nombre, String descripcion, int duracion_min, double precio) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.duracion_min = duracion_min;
        this.precio = precio;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public int getDuracionMin() { return duracion_min; }
    public double getPrecio() { return precio; }

    @Override
    public String toString() {
        return nombre;
    }
}
