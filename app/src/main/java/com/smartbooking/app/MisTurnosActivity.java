package com.smartbooking.app;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.smartbooking.app.api.ApiClientV2;
import com.smartbooking.app.api.ApiError;
import com.smartbooking.app.data.SessionManager;
import com.smartbooking.app.model.ActualizarTurno;
import com.smartbooking.app.model.Disponibilidad;
import com.smartbooking.app.model.Turno;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MisTurnosActivity extends AppCompatActivity {

    private RecyclerView recycler;
    private TextView txtEstado;
    private TurnoAdapter adapter;
    private final List<Turno> datos = new ArrayList<>();
    private final SimpleDateFormat formatoFecha =
            new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    /** Acciones que puede pedir el adapter sobre un turno. */
    public interface AccionesTurno {
        void reprogramar(Turno turno);
        void cancelar(Turno turno);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mis_turnos);

        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        SessionManager sesion = SessionManager.get(this);
        if (!sesion.haySesion()) {
            Toast.makeText(this, "Inicia sesion para ver tus turnos", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        ApiClientV2.setToken(sesion.getToken());

        recycler = findViewById(R.id.recyclerTurnos);
        txtEstado = findViewById(R.id.txtEstadoTurnos);

        adapter = new TurnoAdapter(datos, new AccionesTurno() {
            @Override
            public void reprogramar(Turno turno) {
                MisTurnosActivity.this.reprogramar(turno);
            }

            @Override
            public void cancelar(Turno turno) {
                MisTurnosActivity.this.cancelar(turno);
            }
        });
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (SessionManager.get(this).haySesion()) {
            cargarTurnos();
        }
    }

    private void cargarTurnos() {
        txtEstado.setText("Cargando turnos...");
        ApiClientV2.getApiService().misTurnos().enqueue(new Callback<List<Turno>>() {
            @Override
            public void onResponse(@NonNull Call<List<Turno>> call,
                                   @NonNull Response<List<Turno>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    datos.clear();
                    datos.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    if (datos.isEmpty()) {
                        txtEstado.setText("Todavia no tenes turnos. Crea uno desde 'Reservar Turno'.");
                    } else {
                        txtEstado.setText("Tus turnos (" + datos.size() + ")");
                    }
                } else if (response.code() == 401) {
                    SessionManager.get(MisTurnosActivity.this).cerrarSesion();
                    ApiClientV2.setToken(null);
                    startActivity(new Intent(MisTurnosActivity.this, LoginActivity.class));
                    finish();
                } else {
                    txtEstado.setText(ApiError.mensaje(response));
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Turno>> call, @NonNull Throwable t) {
                txtEstado.setText("No se pudo conectar al servidor.");
            }
        });
    }

    private void reprogramar(Turno turno) {
        Calendar calendario = Calendar.getInstance();
        DatePickerDialog dialogo = new DatePickerDialog(
                this,
                (view, anio, mes, dia) -> {
                    Calendar elegido = Calendar.getInstance();
                    elegido.set(anio, mes, dia);
                    buscarHorarios(turno, formatoFecha.format(elegido.getTime()));
                },
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)
        );
        dialogo.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialogo.show();
    }

    private void buscarHorarios(Turno turno, String fecha) {
        txtEstado.setText("Buscando horarios disponibles...");
        ApiClientV2.getApiService()
                .disponibilidad(fecha, turno.getServicio())
                .enqueue(new Callback<Disponibilidad>() {
                    @Override
                    public void onResponse(@NonNull Call<Disponibilidad> call,
                                           @NonNull Response<Disponibilidad> response) {
                        txtEstado.setText("Tus turnos (" + datos.size() + ")");
                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(MisTurnosActivity.this,
                                    ApiError.mensaje(response), Toast.LENGTH_LONG).show();
                            return;
                        }
                        final List<String> slots = response.body().getSlots();
                        if (slots.isEmpty()) {
                            Toast.makeText(MisTurnosActivity.this,
                                    "No hay horarios disponibles ese dia.",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }
                        new AlertDialog.Builder(MisTurnosActivity.this)
                                .setTitle("Nuevo horario para el " + fecha)
                                .setItems(slots.toArray(new String[0]),
                                        (dialogo, indice) ->
                                                aplicarReprogramacion(turno, fecha, slots.get(indice)))
                                .setNegativeButton("Cancelar", null)
                                .show();
                    }

                    @Override
                    public void onFailure(@NonNull Call<Disponibilidad> call,
                                          @NonNull Throwable t) {
                        txtEstado.setText("Tus turnos (" + datos.size() + ")");
                        Toast.makeText(MisTurnosActivity.this,
                                "No se pudo consultar la disponibilidad.",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void aplicarReprogramacion(Turno turno, String fecha, String hora) {
        ApiClientV2.getApiService()
                .actualizarTurno(turno.getId(), ActualizarTurno.reprogramar(fecha, hora))
                .enqueue(new Callback<Turno>() {
                    @Override
                    public void onResponse(@NonNull Call<Turno> call,
                                           @NonNull Response<Turno> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(MisTurnosActivity.this,
                                    "Turno reprogramado.", Toast.LENGTH_SHORT).show();
                            cargarTurnos();
                        } else {
                            Toast.makeText(MisTurnosActivity.this,
                                    ApiError.mensaje(response), Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Turno> call, @NonNull Throwable t) {
                        Toast.makeText(MisTurnosActivity.this,
                                "No se pudo conectar al servidor.", Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void cancelar(Turno turno) {
        new AlertDialog.Builder(this)
                .setTitle("Cancelar turno")
                .setMessage("Queres cancelar el turno de " + turno.getServicioNombre()
                        + " del " + turno.getFecha() + " a las " + turno.getHora() + "?")
                .setPositiveButton("Si, cancelar", (dialogo, which) -> confirmarCancelacion(turno))
                .setNegativeButton("Volver", null)
                .show();
    }

    private void confirmarCancelacion(Turno turno) {
        ApiClientV2.getApiService().cancelarTurno(turno.getId())
                .enqueue(new Callback<Turno>() {
                    @Override
                    public void onResponse(@NonNull Call<Turno> call,
                                           @NonNull Response<Turno> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(MisTurnosActivity.this,
                                    "Turno cancelado.", Toast.LENGTH_SHORT).show();
                            cargarTurnos();
                        } else {
                            Toast.makeText(MisTurnosActivity.this,
                                    ApiError.mensaje(response), Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Turno> call, @NonNull Throwable t) {
                        Toast.makeText(MisTurnosActivity.this,
                                "No se pudo conectar al servidor.", Toast.LENGTH_LONG).show();
                    }
                });
    }



    // --- Adapter interno ---
    private static class TurnoAdapter extends RecyclerView.Adapter<TurnoAdapter.VH> {

        private final List<Turno> items;
        private final AccionesTurno acciones;

        TurnoAdapter(List<Turno> items, AccionesTurno acciones) {
            this.items = items;
            this.acciones = acciones;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_turno, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            Turno t = items.get(position);
            holder.servicio.setText(t.getServicioNombre());
            holder.cliente.setText("Cliente: " + safe(t.getCliente()));
            holder.fecha.setText(safe(t.getFecha()) + "  " + safe(t.getHora()));
            String profesional = t.getProfesionalNombre();
            holder.profesional.setText("Profesional: "
                    + (profesional == null || profesional.isEmpty()
                    ? "sin asignar" : profesional));
            holder.estado.setText("Estado: " + safe(t.getEstado()));

            boolean pendiente = t.estaPendiente();
            holder.btnReprogramar.setVisibility(pendiente ? View.VISIBLE : View.GONE);
            holder.btnCancelar.setVisibility(pendiente ? View.VISIBLE : View.GONE);
            holder.btnReprogramar.setOnClickListener(v -> acciones.reprogramar(t));
            holder.btnCancelar.setOnClickListener(v -> acciones.cancelar(t));
        }

        private static String safe(String valor) {
            return valor == null ? "" : valor;
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            TextView servicio;
            TextView cliente;
            TextView fecha;
            TextView profesional;
            TextView estado;
            Button btnReprogramar;
            Button btnCancelar;

            VH(@NonNull View itemView) {
                super(itemView);
                servicio = itemView.findViewById(R.id.txtServicioTurno);
                cliente = itemView.findViewById(R.id.txtClienteTurno);
                fecha = itemView.findViewById(R.id.txtFechaTurno);
                profesional = itemView.findViewById(R.id.txtProfesionalTurno);
                estado = itemView.findViewById(R.id.txtEstadoTurno);
                btnReprogramar = itemView.findViewById(R.id.btnReprogramarTurno);
                btnCancelar = itemView.findViewById(R.id.btnCancelarTurno);
            }
        }
    }
}

