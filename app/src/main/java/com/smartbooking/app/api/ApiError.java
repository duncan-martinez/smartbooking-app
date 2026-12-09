package com.smartbooking.app.api;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import retrofit2.Response;

/** Extrae el mensaje de error que devuelve el backend. */
public class ApiError {

    public static String mensaje(Response<?> response) {
        try {
            if (response.errorBody() != null) {
                String texto = response.errorBody().string();
                JsonObject objeto = new JsonParser().parse(texto).getAsJsonObject();
                if (objeto.has("error")) {
                    return objeto.get("error").getAsString();
                }
            }
        } catch (Exception ignored) {
            // Si no se puede parsear, se usa el mensaje generico.
        }
        if (response.code() == 401) {
            return "Tu sesion vencio. Inicia sesion nuevamente.";
        }
        if (response.code() == 403) {
            return "No tenes permisos para esta accion.";
        }
        return "Error del servidor (codigo " + response.code() + ").";
    }
}
