package com.smartbooking.app.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import com.smartbooking.app.model.AuthResponse;
import com.smartbooking.app.model.Usuario;

/**
 * Guarda access/refresh token y datos del usuario en SharedPreferences cifradas.
 * Si el Keystore no esta disponible, usa un almacenamiento local de respaldo
 * para no romper la app en dispositivos con problemas de hardware.
 */
public class SessionManager {

    private static final String TAG = "SmartBooking";
    private static final String PREFS = "smartbooking_session_secure";
    private static final String PREFS_FALLBACK = "smartbooking_session_fallback";

    private static final String KEY_ACCESS = "access";
    private static final String KEY_REFRESH = "refresh";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_NOMBRE = "nombre";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_ROL = "rol";
    private static final String KEY_TELEFONO = "telefono";
    private static final String KEY_ID = "usuario_id";

    private static SessionManager instancia;
    private final SharedPreferences prefs;

    private SessionManager(Context contexto) {
        Context app = contexto.getApplicationContext();
        SharedPreferences almacenamiento;
        try {
            MasterKey masterKey = new MasterKey.Builder(app)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();
            almacenamiento = EncryptedSharedPreferences.create(
                    app,
                    PREFS,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (Exception e) {
            Log.e(TAG, "No se pudo abrir el almacenamiento cifrado; se usa respaldo local", e);
            almacenamiento = app.getSharedPreferences(PREFS_FALLBACK, Context.MODE_PRIVATE);
        }
        prefs = almacenamiento;
    }

    public static synchronized SessionManager get(Context contexto) {
        if (instancia == null) {
            instancia = new SessionManager(contexto);
        }
        return instancia;
    }

    public void guardarSesion(AuthResponse auth) {
        if (auth == null) {
            return;
        }
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_ACCESS, auth.getAccess());
        editor.putString(KEY_REFRESH, auth.getRefresh());
        editor.apply();
        guardarUsuario(auth.getUsuario());
    }

    public void guardarSesion(String access, Usuario usuario) {
        guardarTokens(access, getRefreshToken());
        guardarUsuario(usuario);
    }

    public void guardarTokens(String access, String refresh) {
        SharedPreferences.Editor editor = prefs.edit();
        if (access != null) {
            editor.putString(KEY_ACCESS, access);
        }
        if (refresh != null) {
            editor.putString(KEY_REFRESH, refresh);
        }
        editor.apply();
    }

    public void guardarUsuario(Usuario usuario) {
        if (usuario == null) {
            return;
        }
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(KEY_ID, usuario.getId());
        editor.putString(KEY_USERNAME, usuario.getUsername());
        editor.putString(KEY_NOMBRE, usuario.getNombre());
        editor.putString(KEY_EMAIL, usuario.getEmail());
        editor.putString(KEY_ROL, usuario.getRol());
        editor.putString(KEY_TELEFONO, usuario.getTelefono());
        editor.apply();
    }

    public String getAccessToken() {
        return prefs.getString(KEY_ACCESS, null);
    }

    /** Alias usado por pantallas antiguas. */
    public String getToken() {
        return getAccessToken();
    }

    public String getRefreshToken() {
        return prefs.getString(KEY_REFRESH, null);
    }

    public int getUsuarioId() {
        return prefs.getInt(KEY_ID, 0);
    }

    public String getUsername() {
        return prefs.getString(KEY_USERNAME, "");
    }

    public String getNombre() {
        String nombre = prefs.getString(KEY_NOMBRE, "");
        return (nombre == null || nombre.isEmpty()) ? getUsername() : nombre;
    }

    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }

    public String getRol() {
        return prefs.getString(KEY_ROL, "cliente");
    }

    public String getTelefono() {
        return prefs.getString(KEY_TELEFONO, "");
    }

    public boolean haySesion() {
        String access = getAccessToken();
        return access != null && !access.isEmpty();
    }

    public boolean esAdmin() {
        return "admin".equals(getRol());
    }

    public void cerrarSesion() {
        prefs.edit().clear().apply();
    }
}
