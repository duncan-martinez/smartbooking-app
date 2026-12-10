package com.smartbooking.app;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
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

import com.smartbooking.app.api.ApiClient;
import com.smartbooking.app.api.ApiError;
import com.smartbooking.app.data.SessionManager;
import com.smartbooking.app.model.ActualizarReserva;
import com.smartbooking.app.model.Reserva;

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
    private ReservaAdapter adapter;
    private final List<Reserva> datos = new ArrayList<>();
    private final SimpleDateFormat formatoFecha =
            new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mis_turnos);

        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        SessionManager sesion = SessionManager.get(this);
        if (!sesion.haySesion()) {
            Toast.makeText(this, "Inicia sesion para ver tus reservas",
                    Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        recycler = findViewById(R.id.recyclerTurnos);
        txtEstado = findViewById(R.id.txtEstadoTurnos);
        adapter = new ReservaAdapter(datos, new AccionesReserva() {
            @Override
            public void reprogramar(Reserva reserva) {
                MisTurnosActivity.this.reprogramar(reserva);
            }

            @Override
            public void cancelar(Reserva reserva) {
                MisTurnosActivity.this.cancelar(reserva);
            }
        });
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (SessionManager.get(this).haySesion()) {
            cargarReservas();
        }
    }

    private void cargarReservas() {
        txtEstado.setText("Cargando reservas...");
        ApiClient.getApiService().reservas(null)
                .enqueue(new Callback<List<Reserva>>() {
                    @Override
                    public void onResponse(@NonNull Call<List<Reserva>> call,
                                           @NonNull Response<List<Reserva>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            datos.clear();
                            datos.addAll(response.body());
                            adapter.notifyDataSetChanged();
                            txtEstado.setText(datos.isEmpty()
                                    ? "Todavia no tenes reservas. Crea una desde 'Reservar la sala'."
                                    : "Tus reservas (" + datos.size() + ")");
                        } else if (ApiError.esSesionVencida(response)) {
                            cerrarSesionYVolver();
                        } else {
                            txtEstado.setText(ApiError.mensaje(response));
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<List<Reserva>> call,
                                          @NonNull Throwable t) {
                        txtEstado.setText(ApiError.mensaje(t));
                    }
                });
    }

    private void reprogramar(Reserva reserva) {
        Calendar calendario = Calendar.getInstance();
        DatePickerDialog dialogo = new DatePickerDialog(
                this,
                (view, anio, mes, dia) -> {
                    Calendar elegido = Calendar.getInstance();
                    elegido.set(anio, mes, dia);
                    elegirHoraInicio(reserva, formatoFecha.format(elegido.getTime()));
                },
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)
        );
        dialogo.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialogo.show();
    }

    private void elegirHoraInicio(Reserva reserva, String fecha) {
        Calendar ahora = Calendar.getInstance();
        new TimePickerDialog(this, (view, hora, minuto) -> {
            String inicio = String.format(Locale.US, "%02d:%02d", hora, minuto);
            elegirHoraFin(reserva, fecha, inicio);
        }, ahora.get(Calendar.HOUR_OF_DAY), ahora.get(Calendar.MINUTE), true).show();
    }

    private void elegirHoraFin(Reserva reserva, String fecha, String inicio) {
        Calendar ahora = Calendar.getInstance();
        new TimePickerDialog(this, (view, hora, minuto) -> {
            String fin = String.format(Locale.US, "%02d:%02d", hora, minuto);
            if (fin.compareTo(inicio) <= 0) {
                Toast.makeText(this,
                        "La hora de fin debe ser posterior a la de inicio",
                        Toast.LENGTH_LONG).show();
                return;
            }
            guardarReprogramacion(reserva, fecha, inicio, fin);
        }, ahora.get(Calendar.HOUR_OF_DAY) + 1, ahora.get(Calendar.MINUTE), true).show();
    }

    private void guardarReprogramacion(Reserva reserva, String fecha,
                                       String inicio, String fin) {
        ApiClient.getApiService()
                .actualizarReserva(
                        reserva.getId(),
                        ActualizarReserva.reprogramar(fecha, inicio, fin)
                )
                .enqueue(new Callback<Reserva>() {
                    @Override
                    public void onResponse(@NonNull Call<Reserva> call,
                                           @NonNull Response<Reserva> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(MisTurnosActivity.this,
                                    "Reserva reprogramada.", Toast.LENGTH_SHORT).show();
                            cargarReservas();
                        } else {
                            Toast.makeText(MisTurnosActivity.this,
                                    ApiError.mensaje(response), Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Reserva> call,
                                          @NonNull Throwable t) {
                        Toast.makeText(MisTurnosActivity.this,
                                ApiError.mensaje(t), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void cancelar(Reserva reserva) {
        new AlertDialog.Builder(this)
                .setTitle("Cancelar reserva")
                .setMessage("Queres cancelar la reserva del " + reserva.getFecha()
                        + " de " + reserva.getHoraInicio() + " a " + reserva.getHoraFin()
                        + "?")
                .setPositiveButton("Si, cancelar",
                        (dialogo, which) -> confirmarCancelacion(reserva))
                .setNegativeButton("Volver", null)
                .show();
    }

    private void confirmarCancelacion(Reserva reserva) {
        ApiClient.getApiService().cancelarReserva(reserva.getId())
                .enqueue(new Callback<Reserva>() {
                    @Override
                    public void onResponse(@NonNull Call<Reserva> call,
                                           @NonNull Response<Reserva> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(MisTurnosActivity.this,
                                    "Reserva cancelada.", Toast.LENGTH_SHORT).show();
                            cargarReservas();
                        } else {
                            Toast.makeText(MisTurnosActivity.this,
                                    ApiError.mensaje(response), Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Reserva> call,
                                          @NonNull Throwable t) {
                        Toast.makeText(MisTurnosActivity.this,
                                ApiError.mensaje(t), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void cerrarSesionYVolver() {
        SessionManager.get(this).cerrarSesion();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    public interface AccionesReserva {
        void reprogramar(Reserva reserva);
        void cancelar(Reserva reserva);
    }

    private static class ReservaAdapter extends RecyclerView.Adapter<ReservaAdapter.VH> {
        private final List<Reserva> items;
        private final AccionesReserva acciones;

        ReservaAdapter(List<Reserva> items, AccionesReserva acciones) {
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
            Reserva r = items.get(position);
            holder.servicio.setText(safe(r.getSalaNombre(), "Sala principal"));
            holder.cliente.setText("Cliente: " + safe(r.getUsuarioNombre(), ""));
            holder.fecha.setText(safe(r.getFecha(), "") + "  "
                    + safe(r.getHoraInicio(), "") + " - " + safe(r.getHoraFin(), ""));
            holder.profesional.setText("Motivo: "
                    + safe(r.getMotivo(), "sin motivo"));
            holder.estado.setText("Estado: " + safe(r.getEstado(), ""));

            boolean pendiente = r.estaPendiente();
            holder.btnReprogramar.setVisibility(pendiente ? View.VISIBLE : View.GONE);
            holder.btnCancelar.setVisibility(
                    r.estaCerrada() ? View.GONE : View.VISIBLE
            );
            holder.btnReprogramar.setOnClickListener(v -> acciones.reprogramar(r));
            holder.btnCancelar.setOnClickListener(v -> acciones.cancelar(r));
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
