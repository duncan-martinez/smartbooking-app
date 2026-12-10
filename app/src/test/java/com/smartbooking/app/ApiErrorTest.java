package com.smartbooking.app;

import static org.junit.Assert.assertEquals;

import com.smartbooking.app.api.ApiError;

import org.junit.Test;

import okhttp3.MediaType;
import okhttp3.ResponseBody;
import retrofit2.Response;

public class ApiErrorTest {

    private Response<?> error(int codigo, String json) {
        return Response.error(
                codigo,
                ResponseBody.create(
                        json,
                        MediaType.parse("application/json")));
    }

    @Test
    public void leeElCampoDetailDelBackend() {
        assertEquals(
                "La sala ya esta reservada en ese horario.",
                ApiError.mensaje(error(400,
                        "{\"detail\":\"La sala ya esta reservada en ese horario.\"}")));
    }

    @Test
    public void leeErroresPorCampo() {
        assertEquals(
                "La hora de fin debe ser posterior a la de inicio.",
                ApiError.mensaje(error(400,
                        "{\"hora_fin\":[\"La hora de fin debe ser posterior a la de inicio.\"]}")));
    }

    @Test
    public void mensajeGenericoPara401() {
        assertEquals(
                "Tu sesion vencio. Inicia sesion nuevamente.",
                ApiError.mensaje(error(401, "{}")));
    }
}
