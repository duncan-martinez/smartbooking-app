package com.smartbooking.app.api;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.Map;

import retrofit2.Response;

/** Extrae el mensaje de error estructurado que devuelve el backend. */
public class ApiError {

    public static String mensaje(Response<?> response) {
        try {
            if (response.errorBody() != null) {
                String texto = response.errorBody().string();
                JsonObject objeto = new JsonParser().parse(texto).getAsJsonObject();
                if (objeto.has("detail") && objeto.get("detail").isJsonPrimitive()) {
                    return objeto.get("detail").getAsString();
                }
                for (Map.Entry<String, JsonElement> entrada : objeto.entrySet()) {
                    JsonElement valor = entrada.getValue();
                    if (valor.isJsonPrimitive()) {
                        return valor.getAsString();
                    }
                    if (valor.isJsonArray() && valor.getAsJsonArray().size() > 0) {
                        return valor.getAsJsonArray().get(0).getAsString();
                    }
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
        if (response.code() == 429) {
            return "Demasiados intentos. Espera un minuto y reintenta.";
        }
        return "Error del servidor (codigo " + response.code() + ").";
    }

    public static String mensaje(Throwable error) {
        return "No se pudo conectar al servidor. Verifica que este encendido.";
    }

    public static boolean esSesionVencida(Response<?> response) {
        return response.code() == 401;
    }
}
