package com.smartbooking.app.api;

import com.smartbooking.app.model.ActualizarTurno;
import com.smartbooking.app.model.Disponibilidad;
import com.smartbooking.app.model.LoginRequest;
import com.smartbooking.app.model.NuevoTurnoV2;
import com.smartbooking.app.model.Profesional;
import com.smartbooking.app.model.RegistroRequest;
import com.smartbooking.app.model.RespuestaAuth;
import com.smartbooking.app.model.RespuestaSimple;
import com.smartbooking.app.model.ResumenAdmin;
import com.smartbooking.app.model.Servicio;
import com.smartbooking.app.model.Turno;
import com.smartbooking.app.model.Usuario;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiServiceV2 {

    // --- Autenticacion ---
    @POST("api/v2/auth/registro/")
    Call<RespuestaAuth> registro(@Body RegistroRequest request);

    @POST("api/v2/auth/login/")
    Call<RespuestaAuth> login(@Body LoginRequest request);

    @POST("api/v2/auth/logout/")
    Call<RespuestaSimple> logout();

    @GET("api/v2/auth/perfil/")
    Call<Usuario> perfil();

    // --- Catalogo y agenda ---
    @GET("api/v2/servicios/")
    Call<List<Servicio>> servicios();

    @GET("api/v2/disponibilidad/")
    Call<Disponibilidad> disponibilidad(
            @Query("fecha") String fecha,
            @Query("servicio") Integer servicio
    );

    // --- Turnos del cliente ---
    @POST("api/v2/turnos/")
    Call<Turno> crearTurno(@Body NuevoTurnoV2 turno);

    @GET("api/v2/mis-turnos/")
    Call<List<Turno>> misTurnos();

    @GET("api/v2/turnos/{id}/")
    Call<Turno> turno(@Path("id") int id);

    @PATCH("api/v2/turnos/{id}/")
    Call<Turno> actualizarTurno(@Path("id") int id, @Body ActualizarTurno cambios);

    @DELETE("api/v2/turnos/{id}/")
    Call<Turno> cancelarTurno(@Path("id") int id);

    // --- Administracion ---
    @GET("api/v2/turnos/")
    Call<List<Turno>> turnos(@Query("estado") String estado);

    @GET("api/v2/profesionales-libres/")
    Call<List<Profesional>> profesionalesLibres(
            @Query("fecha") String fecha,
            @Query("hora") String hora,
            @Query("turno") Integer turno,
            @Query("servicio") Integer servicio
    );

    @GET("api/v2/admin/resumen/")
    Call<ResumenAdmin> resumen();

    @GET("api/v2/admin/profesionales/")
    Call<List<Profesional>> profesionales();
}
