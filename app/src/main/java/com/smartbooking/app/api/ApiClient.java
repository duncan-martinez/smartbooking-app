package com.smartbooking.app.api;

import android.content.Context;
import android.os.Build;
import android.util.Log;

import com.smartbooking.app.BuildConfig;
import com.smartbooking.app.data.SessionManager;
import com.smartbooking.app.model.RefreshRequest;
import com.smartbooking.app.model.RefreshResponse;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Authenticator;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.Route;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Cliente HTTP unico de SmartBooking.
 *
 * La URL se elige sola: emulador -> 10.0.2.2, celular USB -> 127.0.0.1
 * (iniciar_app.bat ejecuta "adb reverse tcp:8000 tcp:8000").
 *
 * Agrega el header "Authorization: Bearer <access>" y, si el access vencio,
 * usa el refresh token una sola vez y reintenta la peticion original.
 */
public class ApiClient {

    private static final String TAG = "SmartBooking";
    private static final String URL_EMULADOR = "http://10.0.2.2:8000/";
    private static final String URL_CELULAR = "http://127.0.0.1:8000/";
    private static final Object LOCK_REFRESH = new Object();

    private static Retrofit retrofit;
    private static Retrofit refreshRetrofit;
    private static SessionManager sesion;

    /** true si la app corre en un emulador; false si corre en un celular real. */
    public static boolean estaEnEmulador() {
        return Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.FINGERPRINT.contains("emulator")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                || Build.MANUFACTURER.contains("Genymotion")
                || Build.HARDWARE.contains("goldfish")
                || Build.HARDWARE.contains("ranchu")
                || Build.PRODUCT.startsWith("sdk_")
                || Build.PRODUCT.contains("vbox86p");
    }

    /** Devuelve la URL del backend que corresponde al dispositivo actual. */
    public static String getBaseUrl() {
        return estaEnEmulador() ? URL_EMULADOR : URL_CELULAR;
    }

    public static synchronized void init(Context contexto) {
        if (retrofit != null) {
            return;
        }
        Context app = contexto.getApplicationContext();
        sesion = SessionManager.get(app);
        String baseUrl = getBaseUrl();
        Log.i(TAG, "Conectando al backend en " + baseUrl
                + " (dispositivo: " + Build.MANUFACTURER + " " + Build.MODEL + ")");

        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(BuildConfig.DEBUG
                ? HttpLoggingInterceptor.Level.BODY
                : HttpLoggingInterceptor.Level.NONE);

        // Cliente sin autenticador: se usa solo para renovar el access token.
        OkHttpClient refreshClient = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .addInterceptor(logging)
                .build();
        refreshRetrofit = new Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .client(refreshClient)
                .build();

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(chain -> {
                    Request original = chain.request();
                    String access = sesion.getAccessToken();
                    Request.Builder builder = original.newBuilder();
                    if (access != null && !access.isEmpty()) {
                        builder.header("Authorization", "Bearer " + access);
                    }
                    builder.header("Accept", "application/json");
                    return chain.proceed(builder.build());
                })
                .authenticator(new TokenAuthenticator())
                .addInterceptor(logging)
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build();

        retrofit = new Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .client(client)
                .build();
    }

    public static Retrofit getClient() {
        if (retrofit == null) {
            throw new IllegalStateException("ApiClient.init(contexto) no fue llamado");
        }
        return retrofit;
    }

    public static ApiService getApiService() {
        return getClient().create(ApiService.class);
    }

    private static class TokenAuthenticator implements Authenticator {
        @Override
        public Request authenticate(Route route, Response response) throws IOException {
            String autorizacion = response.request().header("Authorization");
            if (autorizacion == null || sesion == null) {
                // Login, registro o refresh: no se reintenta automaticamente.
                return null;
            }

            synchronized (LOCK_REFRESH) {
                String accessActual = sesion.getAccessToken();
                if (accessActual != null
                        && !autorizacion.equals("Bearer " + accessActual)) {
                    // Otro hilo ya renovo el token.
                    return response.request().newBuilder()
                            .header("Authorization", "Bearer " + accessActual)
                            .build();
                }

                String refresh = sesion.getRefreshToken();
                if (refresh == null || refresh.isEmpty()) {
                    sesion.cerrarSesion();
                    return null;
                }

                try {
                    retrofit2.Response<RefreshResponse> renovado = refreshRetrofit
                            .create(ApiService.class)
                            .refresh(new RefreshRequest(refresh))
                            .execute();
                    if (renovado.isSuccessful() && renovado.body() != null
                            && renovado.body().getAccess() != null) {
                        String nuevoRefresh = renovado.body().getRefresh() != null
                                ? renovado.body().getRefresh()
                                : refresh;
                        sesion.guardarTokens(
                                renovado.body().getAccess(), nuevoRefresh
                        );
                        return response.request().newBuilder()
                                .header(
                                        "Authorization",
                                        "Bearer " + renovado.body().getAccess()
                                )
                                .build();
                    }
                } catch (IOException e) {
                    Log.w(TAG, "No se pudo renovar el token", e);
                }

                sesion.cerrarSesion();
                return null;
            }
        }
    }
}
