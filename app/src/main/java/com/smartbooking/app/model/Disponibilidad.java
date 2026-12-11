package com.smartbooking.app.model;

import java.util.ArrayList;
import java.util.List;

/** Respuesta de GET /api/v2/disponibilidad/?fecha=&servicio= */
public class Disponibilidad {
    private String fecha;
    private int duracion_min;
    private int capacidad;
    private List<String> slots = new ArrayList<>();

    public String getFecha() { return fecha; }

    public int getDuracionMin() { return duracion_min; }

    public int getCapacidad() { return capacidad; }

    public List<String> getSlots() {
        return slots == null ? new ArrayList<>() : slots;
    }
}
