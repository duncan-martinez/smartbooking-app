package com.smartbooking.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;
import com.smartbooking.app.model.Reserva;

import org.junit.Test;

public class ReservaModelTest {

    @Test
    public void interpretaElContratoDeReserva() {
        String json = "{"
                + "\"id\":7,"
                + "\"usuario\":3,"
                + "\"usuario_username\":\"cliente1\","
                + "\"usuario_nombre\":\"Cliente Uno\","
                + "\"sala\":1,"
                + "\"sala_nombre\":\"Sala principal\","
                + "\"fecha\":\"2026-12-20\","
                + "\"hora_inicio\":\"10:00\","
                + "\"hora_fin\":\"11:00\","
                + "\"motivo\":\"Reunion\","
                + "\"estado\":\"pendiente\""
                + "}";

        Reserva reserva = new Gson().fromJson(json, Reserva.class);

        assertEquals(7, reserva.getId());
        assertEquals("2026-12-20", reserva.getFecha());
        assertEquals("10:00", reserva.getHoraInicio());
        assertEquals("11:00", reserva.getHoraFin());
        assertEquals("Sala principal", reserva.getSalaNombre());
        assertTrue(reserva.estaPendiente());
        assertFalse(reserva.estaCerrada());
    }

    @Test
    public void estadosCerradosNoSePuedenReprogramar() {
        String json = "{\"id\":1,\"estado\":\"cancelada\"}";
        Reserva reserva = new Gson().fromJson(json, Reserva.class);

        assertTrue(reserva.estaCancelada());
        assertTrue(reserva.estaCerrada());
        assertFalse(reserva.estaPendiente());
    }
}
