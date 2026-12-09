package com.smartbooking.app.api;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Cliente HTTP de la API v2. Reutiliza la deteccion automatica de URL de
 * ApiClient (emulador vs celular) y agrega el header de autenticacion.
 */
public class ApiClientV2 {

    private static Retrofit retrofit = null;
    private static String token = null;

    public static void setToken(String nuevoToken) {
        token = nuevoToken;
        retrofit = null;
    }

    public static String getToken() {
        return token;
    }

    public static Retrofit getClient() {
        if (retrofit == null) {
            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(chain -> {
                        Request original = chain.request();
                        Request.Builder builder = original.newBuilder();
                        if (token != null && !token.isEmpty()) {
                            builder.header("Authorization", "Token " + token);
                        }
                        return chain.proceed(builder.build());
                    })
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(15, TimeUnit.SECONDS)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(ApiClient.getBaseUrl())
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();
        }
        return retrofit;
    }

    public static ApiServiceV2 getApiService() {
        return getClient().create(ApiServiceV2.class);
    }
}
