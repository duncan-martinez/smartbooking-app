package com.smartbooking.app.api;

import com.smartbooking.app.model.ActualizarReserva;
import com.smartbooking.app.model.ActualizarTurno;
import com.smartbooking.app.model.AuthResponse;
import com.smartbooking.app.model.Disponibilidad;
import com.smartbooking.app.model.LoginRequest;
import com.smartbooking.app.model.NuevaReserva;
import com.smartbooking.app.model.NuevoTurno;
import com.smartbooking.app.model.PerfilRequest;
import com.smartbooking.app.model.RefreshRequest;
import com.smartbooking.app.model.RefreshResponse;
import com.smartbooking.app.model.RegistroRequest;
import com.smartbooking.app.model.Reserva;
import com.smartbooking.app.model.Servicio;
import com.smartbooking.app.model.Turno;
import com.smartbooking.app.model.Usuario;
import com.smartbooking.app.model.UsuarioAdminRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // --- Autenticacion JWT ---
    @POST("api/auth/register/")
    Call<AuthResponse> registro(@Body RegistroRequest request);

    @POST("api/auth/login/")
    Call<AuthResponse> login(@Body LoginRequest request);

    @POST("api/auth/refresh/")
    Call<RefreshResponse> refresh(@Body RefreshRequest request);

    @POST("api/auth/logout/")
    Call<Void> logout(@Body RefreshRequest request);

    // --- Perfil ---
    @GET("api/perfil/")
    Call<Usuario> perfil();

    @PATCH("api/perfil/")
    Call<Usuario> actualizarPerfil(@Body PerfilRequest request);

    // --- Reservas de la sala unica ---
    @GET("api/reservas/")
    Call<List<Reserva>> reservas(@Query("estado") String estado);

    @GET("api/reservas/{id}/")
    Call<Reserva> reserva(@Path("id") int id);

    @POST("api/reservas/")
    Call<Reserva> crearReserva(@Body NuevaReserva reserva);

    @PATCH("api/reservas/{id}/")
    Call<Reserva> actualizarReserva(
            @Path("id") int id, @Body ActualizarReserva cambios
    );

    @POST("api/reservas/{id}/cancelar/")
    Call<Reserva> cancelarReserva(@Path("id") int id);

    // --- Administracion de usuarios ---
    @GET("api/usuarios/")
    Call<List<Usuario>> usuarios(
            @Query("search") String search,
            @Query("rol") String rol,
            @Query("activo") String activo
    );

    @PATCH("api/usuarios/{id}/")
    Call<Usuario> actualizarUsuario(
            @Path("id") int id, @Body UsuarioAdminRequest request
    );

    // --- Catalogo publico / health check ---
    @GET("api/servicios/")
    Call<List<Servicio>> obtenerServicios();

    // --- Turnos por servicio (API v2) ---
    @GET("api/v2/servicios/")
    Call<List<Servicio>> serviciosV2();

    @GET("api/v2/disponibilidad/")
    Call<Disponibilidad> disponibilidad(
            @Query("fecha") String fecha,
            @Query("servicio") int servicioId
    );

    @POST("api/v2/turnos/")
    Call<Turno> crearTurno(@Body NuevoTurno turno);

    @GET("api/v2/mis-turnos/")
    Call<List<Turno>> misTurnos();

    @PATCH("api/v2/turnos/{id}/")
    Call<Turno> actualizarTurno(@Path("id") int id, @Body ActualizarTurno cambios);

    @DELETE("api/v2/turnos/{id}/")
    Call<Turno> cancelarTurno(@Path("id") int id);
}
