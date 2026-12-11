package com.smartbooking.app;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.smartbooking.app.api.ApiClient;
import com.smartbooking.app.api.ApiError;
import com.smartbooking.app.data.SessionManager;
import com.smartbooking.app.model.Disponibilidad;
import com.smartbooking.app.model.NuevoTurno;
import com.smartbooking.app.model.Servicio;
import com.smartbooking.app.model.Turno;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Reserva de un turno para un servicio: servicio + fecha + horario libre.
 *
 * Usa la API v2 del backend:
 *   GET  /api/v2/servicios/
 *   GET  /api/v2/disponibilidad/?fecha=YYYY-MM-DD&servicio=ID
 *   POST /api/v2/turnos/
 */
public class ReservarTurnoActivity extends AppCompatActivity {

    private Spinner spinnerServicios, spinnerHorarios;
    private TextView txtDetalleServicio, txtEstadoHorarios;
    private EditText edtFecha, edtMotivo;
    private Button btnVerHorarios, btnConfirmar;
    private ProgressBar progress;

    private final List<Servicio> servicios = new ArrayList<>();
    private final List<String> etiquetasServicios = new ArrayList<>();
    private final List<String> horarios = new ArrayList<>();
    private ArrayAdapter<String> adaptadorServicios;
    private ArrayAdapter<String> adaptadorHorarios;

    private final SimpleDateFormat formatoFecha =
            new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservar_turno);

        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        SessionManager sesion = SessionManager.get(this);
        if (!sesion.haySesion()) {
            Toast.makeText(this, "Inicia sesion para reservar un turno",
                    Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        spinnerServicios = findViewById(R.id.spinnerServicios);
        spinnerHorarios = findViewById(R.id.spinnerHorarios);
        txtDetalleServicio = findViewById(R.id.txtDetalleServicio);
        txtEstadoHorarios = findViewById(R.id.txtEstadoHorarios);
        edtFecha = findViewById(R.id.edtFechaTurno);
        edtMotivo = findViewById(R.id.edtMotivoTurno);
        btnVerHorarios = findViewById(R.id.btnVerHorarios);
        btnConfirmar = findViewById(R.id.btnConfirmarTurno);
        progress = findViewById(R.id.progressTurno);

        prepararSpinners();

        edtFecha.setOnClickListener(v -> elegirFecha());
        btnVerHorarios.setOnClickListener(v -> cargarHorarios());
        btnConfirmar.setOnClickListener(v -> confirmarTurno());

        cargarServicios();
    }

    private void prepararSpinners() {
        adaptadorServicios = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, etiquetasServicios);
        adaptadorServicios.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinnerServicios.setAdapter(adaptadorServicios);
        spinnerServicios.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                mostrarDetalleServicio();
                limpiarHorarios();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        adaptadorHorarios = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, horarios);
        adaptadorHorarios.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinnerHorarios.setAdapter(adaptadorHorarios);
    }

    private void cargarServicios() {
        progress.setVisibility(View.VISIBLE);
        txtDetalleServicio.setText("Cargando servicios...");

        ApiClient.getApiService().serviciosV2()
                .enqueue(new Callback<List<Servicio>>() {
                    @Override
                    public void onResponse(@NonNull Call<List<Servicio>> call,
                                           @NonNull Response<List<Servicio>> response) {
                        progress.setVisibility(View.GONE);
                        if (response.isSuccessful() && response.body() != null) {
                            servicios.clear();
                            servicios.addAll(response.body());
                            etiquetasServicios.clear();
                            for (Servicio servicio : servicios) {
                                etiquetasServicios.add(servicio.getNombre());
                            }
                            adaptadorServicios.notifyDataSetChanged();
                            if (servicios.isEmpty()) {
                                txtDetalleServicio.setText(
                                        "No hay servicios cargados. Avisa al local.");
                                btnConfirmar.setEnabled(false);
                                btnVerHorarios.setEnabled(false);
                            } else {
                                mostrarDetalleServicio();
                            }
                        } else if (ApiError.esSesionVencida(response)) {
                            cerrarSesionYVolver();
                        } else {
                            txtDetalleServicio.setText(ApiError.mensaje(response));
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<List<Servicio>> call,
                                          @NonNull Throwable t) {
                        progress.setVisibility(View.GONE);
                        txtDetalleServicio.setText(ApiError.mensaje(t));
                    }
                });
    }

    private void mostrarDetalleServicio() {
        Servicio servicio = servicioSeleccionado();
        if (servicio == null) {
            return;
        }
        String descripcion = servicio.getDescripcion() == null
                ? "" : servicio.getDescripcion().trim();
        txtDetalleServicio.setText(
                servicio.getDuracionMin() + " minutos  -  $"
                        + Math.round(servicio.getPrecio())
                        + (descripcion.isEmpty() ? "" : "  -  " + descripcion));
    }

    private Servicio servicioSeleccionado() {
        int posicion = spinnerServicios.getSelectedItemPosition();
        if (posicion < 0 || posicion >= servicios.size()) {
            return null;
        }
        return servicios.get(posicion);
    }

    private void elegirFecha() {
        Calendar calendario = Calendar.getInstance();
        DatePickerDialog dialogo = new DatePickerDialog(
                this,
                (view, anio, mes, dia) -> {
                    Calendar elegido = Calendar.getInstance();
                    elegido.set(anio, mes, dia);
                    edtFecha.setText(formatoFecha.format(elegido.getTime()));
                    limpiarHorarios();
                },
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)
        );
        dialogo.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialogo.show();
    }

    private void limpiarHorarios() {
        horarios.clear();
        if (adaptadorHorarios != null) {
            adaptadorHorarios.notifyDataSetChanged();
        }
        if (txtEstadoHorarios != null) {
            txtEstadoHorarios.setText("Elegi una fecha y toca 'Ver horarios libres'");
        }
    }

    private void cargarHorarios() {
        Servicio servicio = servicioSeleccionado();
        String fecha = edtFecha.getText().toString().trim();

        if (servicio == null) {
            Toast.makeText(this, "Elegi un servicio", Toast.LENGTH_SHORT).show();
            return;
        }
        if (fecha.isEmpty()) {
            Toast.makeText(this, "Elegi la fecha del turno", Toast.LENGTH_SHORT).show();
            return;
        }

        progress.setVisibility(View.VISIBLE);
        btnVerHorarios.setEnabled(false);
        txtEstadoHorarios.setText("Buscando horarios libres...");

        ApiClient.getApiService().disponibilidad(fecha, servicio.getId())
                .enqueue(new Callback<Disponibilidad>() {
                    @Override
                    public void onResponse(@NonNull Call<Disponibilidad> call,
                                           @NonNull Response<Disponibilidad> response) {
                        progress.setVisibility(View.GONE);
                        btnVerHorarios.setEnabled(true);
                        if (response.isSuccessful() && response.body() != null) {
                            horarios.clear();
                            horarios.addAll(response.body().getSlots());
                            adaptadorHorarios.notifyDataSetChanged();
                            if (horarios.isEmpty()) {
                                txtEstadoHorarios.setText(
                                        "No quedan horarios libres ese dia. Proba otra fecha.");
                            } else {
                                txtEstadoHorarios.setText(
                                        "Horarios libres para "
                                                + response.body().getDuracionMin()
                                                + " minutos (" + horarios.size() + ")");
                            }
                        } else if (ApiError.esSesionVencida(response)) {
                            cerrarSesionYVolver();
                        } else {
                            txtEstadoHorarios.setText(ApiError.mensaje(response));
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Disponibilidad> call,
                                          @NonNull Throwable t) {
                        progress.setVisibility(View.GONE);
                        btnVerHorarios.setEnabled(true);
                        txtEstadoHorarios.setText(ApiError.mensaje(t));
                    }
                });
    }

    private void confirmarTurno() {
        Servicio servicio = servicioSeleccionado();
        String fecha = edtFecha.getText().toString().trim();
        String motivo = edtMotivo.getText().toString().trim();

        if (servicio == null) {
            Toast.makeText(this, "Elegi un servicio", Toast.LENGTH_SHORT).show();
            return;
        }
        if (fecha.isEmpty()) {
            Toast.makeText(this, "Elegi la fecha del turno", Toast.LENGTH_SHORT).show();
            return;
        }
        if (horarios.isEmpty() || spinnerHorarios.getSelectedItemPosition() < 0) {
            Toast.makeText(this, "Toca 'Ver horarios libres' y elegi un horario",
                    Toast.LENGTH_LONG).show();
            return;
        }

        String hora = horarios.get(spinnerHorarios.getSelectedItemPosition());
        progress.setVisibility(View.VISIBLE);
        btnConfirmar.setEnabled(false);

        ApiClient.getApiService()
                .crearTurno(new NuevoTurno(servicio.getId(), fecha, hora, motivo))
                .enqueue(new Callback<Turno>() {
                    @Override
                    public void onResponse(@NonNull Call<Turno> call,
                                           @NonNull Response<Turno> response) {
                        progress.setVisibility(View.GONE);
                        btnConfirmar.setEnabled(true);
                        if (response.isSuccessful() && response.body() != null) {
                            Turno turno = response.body();
                            Toast.makeText(ReservarTurnoActivity.this,
                                    "Turno reservado: " + turno.getServicioNombre()
                                            + ", " + turno.getFecha() + " a las "
                                            + turno.getHora()
                                            + ". Queda pendiente de confirmacion.",
                                    Toast.LENGTH_LONG).show();
                            finish();
                        } else if (ApiError.esSesionVencida(response)) {
                            cerrarSesionYVolver();
                        } else {
                            Toast.makeText(ReservarTurnoActivity.this,
                                    ApiError.mensaje(response), Toast.LENGTH_LONG).show();
                            // El horario pudo ocuparse mientras tanto: se refresca.
                            cargarHorarios();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Turno> call, @NonNull Throwable t) {
                        progress.setVisibility(View.GONE);
                        btnConfirmar.setEnabled(true);
                        Toast.makeText(ReservarTurnoActivity.this,
                                ApiError.mensaje(t), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void cerrarSesionYVolver() {
        SessionManager.get(this).cerrarSesion();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
