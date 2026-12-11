package com.smartbooking.app;

import android.app.AlertDialog;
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
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.smartbooking.app.api.ApiClient;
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

/**
 * Turnos del cliente logueado (API v2): listar, reprogramar y cancelar.
 *
 *   GET    /api/v2/mis-turnos/
 *   GET    /api/v2/disponibilidad/?fecha=&servicio=
 *   PATCH  /api/v2/turnos/{id}/
 *   DELETE /api/v2/turnos/{id}/
 */
public class MisTurnosServicioActivity extends AppCompatActivity {

    private RecyclerView recycler;
    private TextView txtEstado;

    private final List<Turno> datos = new ArrayList<>();
    private TurnoAdapter adaptador;

    private final SimpleDateFormat formatoFecha =
            new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mis_turnos_servicio);

        if (!SessionManager.get(this).haySesion()) {
            Toast.makeText(this, "Inicia sesion para ver tus turnos",
                    Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        recycler = findViewById(R.id.recyclerMisTurnos);
        txtEstado = findViewById(R.id.txtEstadoMisTurnos);

        adaptador = new TurnoAdapter(datos, new OnAccionTurno() {
            @Override
            public void reprogramar(Turno turno) {
                elegirFechaReprogramar(turno);
            }

            @Override
            public void cancelar(Turno turno) {
                confirmarCancelacion(turno);
            }
        });

        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adaptador);

        cargarTurnos();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adaptador != null) {
            cargarTurnos();
        }
    }

    private void cargarTurnos() {
        txtEstado.setText("Cargando turnos...");
        ApiClient.getApiService().misTurnos()
                .enqueue(new Callback<List<Turno>>() {
                    @Override
                    public void onResponse(@NonNull Call<List<Turno>> call,
                                           @NonNull Response<List<Turno>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            datos.clear();
                            datos.addAll(response.body());
                            adaptador.notifyDataSetChanged();
                            txtEstado.setText(datos.isEmpty()
                                    ? "Todavia no reservaste ningun turno."
                                    : "Tus turnos: " + datos.size());
                        } else if (ApiError.esSesionVencida(response)) {
                            cerrarSesionYVolver();
                        } else {
                            txtEstado.setText(ApiError.mensaje(response));
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<List<Turno>> call,
                                          @NonNull Throwable t) {
                        txtEstado.setText(ApiError.mensaje(t));
                    }
                });
    }

    private void cerrarSesionYVolver() {
        SessionManager.get(this).cerrarSesion();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    private void elegirFechaReprogramar(Turno turno) {
        Calendar calendario = Calendar.getInstance();
        DatePickerDialog dialogo = new DatePickerDialog(
                this,
                (view, anio, mes, dia) -> {
                    Calendar elegido = Calendar.getInstance();
                    elegido.set(anio, mes, dia);
                    String fecha = formatoFecha.format(elegido.getTime());
                    buscarHorariosPara(turno, fecha);
                },
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)
        );
        dialogo.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialogo.setTitle("Nueva fecha para " + turno.getServicioNombre());
        dialogo.show();
    }

    private void buscarHorariosPara(Turno turno, String fecha) {
        txtEstado.setText("Buscando horarios libres...");
        ApiClient.getApiService().disponibilidad(fecha, turno.getServicio())
                .enqueue(new Callback<Disponibilidad>() {
                    @Override
                    public void onResponse(@NonNull Call<Disponibilidad> call,
                                           @NonNull Response<Disponibilidad> response) {
                        txtEstado.setText("Tus turnos: " + datos.size());
                        if (response.isSuccessful() && response.body() != null) {
                            List<String> slots = response.body().getSlots();
                            if (slots.isEmpty()) {
                                Toast.makeText(MisTurnosServicioActivity.this,
                                        "No quedan horarios libres ese dia.",
                                        Toast.LENGTH_LONG).show();
                                return;
                            }
                            mostrarHorarios(turno, fecha, slots);
                        } else if (ApiError.esSesionVencida(response)) {
                            cerrarSesionYVolver();
                        } else {
                            Toast.makeText(MisTurnosServicioActivity.this,
                                    ApiError.mensaje(response), Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Disponibilidad> call,
                                          @NonNull Throwable t) {
                        txtEstado.setText("Tus turnos: " + datos.size());
                        Toast.makeText(MisTurnosServicioActivity.this,
                                ApiError.mensaje(t), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void mostrarHorarios(Turno turno, String fecha, List<String> slots) {
        new AlertDialog.Builder(this)
                .setTitle("Horarios libres del " + fecha)
                .setItems(slots.toArray(new String[0]), (dialogo, indice) ->
                        reprogramar(turno, fecha, slots.get(indice)))
                .setNegativeButton("Cerrar", null)
                .show();
    }

    private void reprogramar(Turno turno, String fecha, String hora) {
        txtEstado.setText("Reprogramando turno...");
        ApiClient.getApiService()
                .actualizarTurno(turno.getId(), ActualizarTurno.reprogramar(fecha, hora))
                .enqueue(new Callback<Turno>() {
                    @Override
                    public void onResponse(@NonNull Call<Turno> call,
                                           @NonNull Response<Turno> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Toast.makeText(MisTurnosServicioActivity.this,
                                    "Turno reprogramado para el " + fecha
                                            + " a las " + hora,
                                    Toast.LENGTH_LONG).show();
                            cargarTurnos();
                        } else if (ApiError.esSesionVencida(response)) {
                            cerrarSesionYVolver();
                        } else {
                            Toast.makeText(MisTurnosServicioActivity.this,
                                    ApiError.mensaje(response), Toast.LENGTH_LONG).show();
                            cargarTurnos();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Turno> call, @NonNull Throwable t) {
                        Toast.makeText(MisTurnosServicioActivity.this,
                                ApiError.mensaje(t), Toast.LENGTH_LONG).show();
                        cargarTurnos();
                    }
                });
    }

    private void confirmarCancelacion(Turno turno) {
        new AlertDialog.Builder(this)
                .setTitle("Cancelar turno")
                .setMessage("Queres cancelar " + turno.getServicioNombre()
                        + " del " + turno.getFecha() + " a las " + turno.getHora() + "?")
                .setPositiveButton("Si, cancelar", (dialogo, which) -> cancelar(turno))
                .setNegativeButton("No", null)
                .show();
    }

    private void cancelar(Turno turno) {
        txtEstado.setText("Cancelando turno...");
        ApiClient.getApiService().cancelarTurno(turno.getId())
                .enqueue(new Callback<Turno>() {
                    @Override
                    public void onResponse(@NonNull Call<Turno> call,
                                           @NonNull Response<Turno> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(MisTurnosServicioActivity.this,
                                    "Turno cancelado.", Toast.LENGTH_SHORT).show();
                            cargarTurnos();
                        } else if (ApiError.esSesionVencida(response)) {
                            cerrarSesionYVolver();
                        } else {
                            Toast.makeText(MisTurnosServicioActivity.this,
                                    ApiError.mensaje(response), Toast.LENGTH_LONG).show();
                            cargarTurnos();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Turno> call, @NonNull Throwable t) {
                        Toast.makeText(MisTurnosServicioActivity.this,
                                ApiError.mensaje(t), Toast.LENGTH_LONG).show();
                        cargarTurnos();
                    }
                });
    }

    public interface OnAccionTurno {
        void reprogramar(Turno turno);

        void cancelar(Turno turno);
    }

    private static class TurnoAdapter extends RecyclerView.Adapter<TurnoAdapter.VH> {

        private final List<Turno> items;
        private final OnAccionTurno listener;

        TurnoAdapter(List<Turno> items, OnAccionTurno listener) {
            this.items = items;
            this.listener = listener;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View vista = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_turno_servicio, parent, false);
            return new VH(vista);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            Turno turno = items.get(position);
            holder.servicio.setText(safe(turno.getServicioNombre(), "Servicio"));
            holder.fecha.setText(safe(turno.getFecha(), "")
                    + "  " + safe(turno.getHora(), "")
                    + (turno.getDuracionMin() > 0
                    ? "  (" + turno.getDuracionMin() + " min)" : ""));
            holder.profesional.setText(turno.getProfesionalNombre() == null
                    || turno.getProfesionalNombre().isEmpty()
                    ? "Profesional: a confirmar por el local"
                    : "Profesional: " + turno.getProfesionalNombre());
            holder.motivo.setText(turno.getMotivo() == null || turno.getMotivo().isEmpty()
                    ? "Sin motivo indicado"
                    : "Motivo: " + turno.getMotivo());
            holder.estado.setText("Estado: " + safe(turno.getEstado(), ""));

            boolean editable = turno.estaPendiente();
            holder.btnReprogramar.setEnabled(editable);
            holder.btnCancelar.setEnabled(editable);
            holder.btnReprogramar.setAlpha(editable ? 1f : 0.5f);
            holder.btnCancelar.setAlpha(editable ? 1f : 0.5f);

            holder.btnReprogramar.setOnClickListener(v -> listener.reprogramar(turno));
            holder.btnCancelar.setOnClickListener(v -> listener.cancelar(turno));
        }

        private static String safe(String valor, String defecto) {
            return valor == null || valor.isEmpty() ? defecto : valor;
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            TextView servicio;
            TextView fecha;
            TextView profesional;
            TextView motivo;
            TextView estado;
            Button btnReprogramar;
            Button btnCancelar;

            VH(@NonNull View itemView) {
                super(itemView);
                servicio = itemView.findViewById(R.id.txtServicioItemTurno);
                fecha = itemView.findViewById(R.id.txtFechaItemTurno);
                profesional = itemView.findViewById(R.id.txtProfesionalItemTurno);
                motivo = itemView.findViewById(R.id.txtMotivoItemTurno);
                estado = itemView.findViewById(R.id.txtEstadoItemTurno);
                btnReprogramar = itemView.findViewById(R.id.btnReprogramarItemTurno);
                btnCancelar = itemView.findViewById(R.id.btnCancelarItemTurno);
            }
        }
    }
}
