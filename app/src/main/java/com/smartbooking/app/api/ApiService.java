package com.smartbooking.app.api;

import com.smartbooking.app.model.NuevoTurno;
import com.smartbooking.app.model.Servicio;
import com.smartbooking.app.model.Turno;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface ApiService {

    @GET("api/servicios/")
    Call<List<Servicio>> obtenerServicios();

    @GET("api/turnos/")
    Call<List<Turno>> obtenerTurnos();

    @POST("api/turnos/")
    Call<Turno> crearTurno(@Body NuevoTurno nuevoTurno);
}
