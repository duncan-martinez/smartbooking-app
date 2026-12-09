package com.smartbooking.app.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.smartbooking.app.model.Usuario;

/**
 * Guarda el token y los datos basicos del usuario logueado.
 * La sesion persiste aunque se cierre la app.
 */
public class SessionManager {

    private static final String PREFS = "smartbooking_session";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_NOMBRE = "nombre";
    private static final String KEY_ROL = "rol";
    private static final String KEY_TELEFONO = "telefono";

    private static SessionManager instancia;
    private final SharedPreferences prefs;

    private SessionManager(Context contexto) {
        prefs = contexto.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static synchronized SessionManager get(Context contexto) {
        if (instancia == null) {
            instancia = new SessionManager(contexto);
        }
        return instancia;
    }

    public void guardarSesion(String token, Usuario usuario) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_TOKEN, token);
        if (usuario != null) {
            editor.putString(KEY_USERNAME, usuario.getUsername());
            editor.putString(KEY_NOMBRE, usuario.getNombre());
            editor.putString(KEY_ROL, usuario.getRol());
            editor.putString(KEY_TELEFONO, usuario.getTelefono());
        }
        editor.apply();
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public String getUsername() {
        return prefs.getString(KEY_USERNAME, "");
    }

    public String getNombre() {
        String nombre = prefs.getString(KEY_NOMBRE, "");
        return (nombre == null || nombre.isEmpty()) ? getUsername() : nombre;
    }

    public String getRol() {
        return prefs.getString(KEY_ROL, "cliente");
    }

    public String getTelefono() {
        return prefs.getString(KEY_TELEFONO, "");
    }

    public boolean haySesion() {
        String token = getToken();
        return token != null && !token.isEmpty();
    }

    public boolean esAdmin() {
        return "admin".equals(getRol());
    }

    public void cerrarSesion() {
        prefs.edit().clear().apply();
    }
}
