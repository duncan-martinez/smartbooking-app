package com.smartbooking.app;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.smartbooking.app.api.ApiClientV2;
import com.smartbooking.app.api.ApiError;
import com.smartbooking.app.data.DatosRespaldo;
import com.smartbooking.app.data.SessionManager;
import com.smartbooking.app.model.Disponibilidad;
import com.smartbooking.app.model.NuevoTurnoV2;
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

public class ReservarActivity extends AppCompatActivity {

    private Spinner spinner;
    private EditText edtCliente, edtFecha, edtHora, edtMotivo;
    private Button btnConfirmar;
    private ProgressBar progress;
    private final List<Servicio> servicios = new ArrayList<>();
    private ArrayAdapter<Servicio> adapter;
    private final SimpleDateFormat formatoFecha =
            new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservar);

        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        SessionManager sesion = SessionManager.get(this);
        if (!sesion.haySesion()) {
            Toast.makeText(this, "Inicia sesion para reservar", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        ApiClientV2.setToken(sesion.getToken());

        spinner = findViewById(R.id.spinnerServicios);
        edtCliente = findViewById(R.id.edtCliente);
        edtFecha = findViewById(R.id.edtFecha);
        edtHora = findViewById(R.id.edtHora);
        edtMotivo = findViewById(R.id.edtMotivo);
        btnConfirmar = findViewById(R.id.btnConfirmarReserva);
        progress = findViewById(R.id.progressReserva);

        edtCliente.setText(sesion.getNombre());
        edtCliente.setEnabled(false);

        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, servicios);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        edtFecha.setFocusable(false);
        edtFecha.setOnClickListener(v -> elegirFecha());

        edtHora.setFocusable(false);
        edtHora.setOnClickListener(v -> elegirHora());

        spinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view,
                                       int position, long id) {
                edtHora.setText("");
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });

        cargarServiciosSpinner();
        btnConfirmar.setOnClickListener(v -> confirmarReserva());
    }

    private void cargarServiciosSpinner() {
        ApiClientV2.getApiService().servicios().enqueue(new Callback<List<Servicio>>() {
            @Override
            public void onResponse(@NonNull Call<List<Servicio>> call,
                                   @NonNull Response<List<Servicio>> response) {
                List<Servicio> lista;
                if (response.isSuccessful() && response.body() != null
                        && !response.body().isEmpty()) {
                    lista = response.body();
                } else {
                    lista = DatosRespaldo.servicios();
                }
                aplicarServicios(lista);
            }

            @Override
            public void onFailure(@NonNull Call<List<Servicio>> call, @NonNull Throwable t) {
                aplicarServicios(DatosRespaldo.servicios());
            }
        });
    }

    private void aplicarServicios(List<Servicio> lista) {
        servicios.clear();
        servicios.addAll(lista);
        adapter.notifyDataSetChanged();
    }

    private void elegirFecha() {
        Calendar calendario = Calendar.getInstance();
        DatePickerDialog dialogo = new DatePickerDialog(
                this,
                (view, anio, mes, dia) -> {
                    Calendar elegido = Calendar.getInstance();
                    elegido.set(anio, mes, dia);
                    edtFecha.setText(formatoFecha.format(elegido.getTime()));
                    edtHora.setText("");
                },
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)
        );
        dialogo.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialogo.show();
    }

    private Servicio servicioSeleccionado() {
        if (servicios.isEmpty()) {
            return null;
        }
        int posicion = spinner.getSelectedItemPosition();
        if (posicion < 0 || posicion >= servicios.size()) {
            return null;
        }
        return servicios.get(posicion);
    }

    private void elegirHora() {
        String fecha = edtFecha.getText().toString().trim();
        Servicio servicio = servicioSeleccionado();
        if (fecha.isEmpty()) {
            Toast.makeText(this, "Primero elegi la fecha", Toast.LENGTH_SHORT).show();
            return;
        }
        if (servicio == null) {
            Toast.makeText(this, "Primero elegi un servicio", Toast.LENGTH_SHORT).show();
            return;
        }

        progress.setVisibility(View.VISIBLE);
        ApiClientV2.getApiService()
                .disponibilidad(fecha, servicio.getId())
                .enqueue(new Callback<Disponibilidad>() {
                    @Override
                    public void onResponse(@NonNull Call<Disponibilidad> call,
                                           @NonNull Response<Disponibilidad> response) {
                        progress.setVisibility(View.GONE);
                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(ReservarActivity.this,
                                    ApiError.mensaje(response), Toast.LENGTH_LONG).show();
                            return;
                        }
                        final List<String> slots = response.body().getSlots();
                        if (slots.isEmpty()) {
                            Toast.makeText(ReservarActivity.this,
                                    "No hay horarios disponibles para esa fecha.",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }
                        new AlertDialog.Builder(ReservarActivity.this)
                                .setTitle("Horarios disponibles")
                                .setItems(slots.toArray(new String[0]),
                                        (dialogo, indice) ->
                                                edtHora.setText(slots.get(indice)))
                                .setNegativeButton("Cancelar", null)
                                .show();
                    }

                    @Override
                    public void onFailure(@NonNull Call<Disponibilidad> call,
                                          @NonNull Throwable t) {
                        progress.setVisibility(View.GONE);
                        Toast.makeText(ReservarActivity.this,
                                "No se pudo consultar la disponibilidad.",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void confirmarReserva() {
        String fecha = edtFecha.getText().toString().trim();
        String hora = edtHora.getText().toString().trim();
        String motivo = edtMotivo.getText().toString().trim();
        Servicio servicio = servicioSeleccionado();

        if (servicio == null) {
            Toast.makeText(this, "Elegi un servicio", Toast.LENGTH_SHORT).show();
            return;
        }
        if (fecha.isEmpty() || hora.isEmpty()) {
            Toast.makeText(this, "Elegi fecha y hora", Toast.LENGTH_SHORT).show();
            return;
        }

        progress.setVisibility(View.VISIBLE);
        btnConfirmar.setEnabled(false);

        ApiClientV2.getApiService()
                .crearTurno(new NuevoTurnoV2(servicio.getId(), fecha, hora, motivo))
                .enqueue(new Callback<Turno>() {
                    @Override
                    public void onResponse(@NonNull Call<Turno> call,
                                           @NonNull Response<Turno> response) {
                        progress.setVisibility(View.GONE);
                        btnConfirmar.setEnabled(true);
                        if (response.isSuccessful()) {
                            Toast.makeText(ReservarActivity.this,
                                    "Turno reservado. Queda pendiente de confirmacion.",
                                    Toast.LENGTH_LONG).show();
                            finish();
                        } else {
                            Toast.makeText(ReservarActivity.this,
                                    ApiError.mensaje(response), Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Turno> call, @NonNull Throwable t) {
                        progress.setVisibility(View.GONE);
                        btnConfirmar.setEnabled(true);
                        Toast.makeText(ReservarActivity.this,
                                "No se pudo conectar al servidor.", Toast.LENGTH_LONG).show();
                    }
                });
    }
}


