package com.smartbooking.app.api;

import android.os.Build;
import android.util.Log;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    /*
     * La direccion del backend se elige SOLA, no hay que tocar nada a mano:
     *
     *   - EMULADOR Android  -> http://10.0.2.2:8000/
     *     (10.0.2.2 es el "localhost" de la PC visto desde el emulador)
     *
     *   - CELULAR fisico por cable USB -> http://127.0.0.1:8000/
     *     El script iniciar_app.bat ejecuta "adb reverse tcp:8000 tcp:8000",
     *     que hace que el 127.0.0.1 del celular apunte al puerto 8000 de la PC.
     *     Asi no importa la red WiFi ni el firewall de Windows.
     *
     * No hace falta recompilar dos veces ni cambiar esta clase segun el caso.
     */

    private static final String TAG = "SmartBooking";

    private static final String URL_EMULADOR = "http://10.0.2.2:8000/";
    private static final String URL_CELULAR = "http://127.0.0.1:8000/";

    private static Retrofit retrofit = null;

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

    public static Retrofit getClient() {
        if (retrofit == null) {
            String baseUrl = getBaseUrl();
            Log.i(TAG, "Conectando al backend en " + baseUrl
                    + " (dispositivo: " + Build.MANUFACTURER + " " + Build.MODEL + ")");

            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(10, TimeUnit.SECONDS)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(baseUrl)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();
        }
        return retrofit;
    }

    public static ApiService getApiService() {
        return getClient().create(ApiService.class);
    }
}
