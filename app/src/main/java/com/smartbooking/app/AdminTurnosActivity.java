package com.smartbooking.app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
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

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Panel del administrador para confirmar, completar o cancelar reservas. */
public class AdminTurnosActivity extends AppCompatActivity {

    private static final String[] ETIQUETAS = {
            "Pendientes", "Confirmadas", "Completadas", "Canceladas", "Todas"
    };
    private static final String[] VALORES = {
            "pendiente", "confirmado", "completada", "cancelada", null
    };

    private RecyclerView recycler;
    private TextView txtEstado, txtResumen;
    private ProgressBar progress;
    private Spinner spinnerFiltro;
    private ReservaAdminAdapter adapter;
    private final List<Reserva> datos = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_turnos);

        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        SessionManager sesion = SessionManager.get(this);
        if (!sesion.haySesion() || !sesion.esAdmin()) {
            Toast.makeText(this, "Solo el administrador puede entrar aqui",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        recycler = findViewById(R.id.recyclerAdmin);
        txtEstado = findViewById(R.id.txtEstadoAdmin);
        txtResumen = findViewById(R.id.txtResumenAdmin);
        progress = findViewById(R.id.progressAdmin);
        spinnerFiltro = findViewById(R.id.spinnerFiltroEstado);
        txtResumen.setText("Administracion de la sala unica");

        ArrayAdapter<String> filtro = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, ETIQUETAS);
        filtro.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFiltro.setAdapter(filtro);
        spinnerFiltro.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view,
                                       int position, long id) {
                cargarReservas();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });

        adapter = new ReservaAdminAdapter(datos, this::gestionarReserva);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);
        cargarReservas();
    }

    private void cargarReservas() {
        if (adapter == null) {
            return;
        }
        String estado = VALORES[spinnerFiltro.getSelectedItemPosition()];
        progress.setVisibility(View.VISIBLE);
        txtEstado.setText("Cargando reservas...");
        ApiClient.getApiService().reservas(estado)
                .enqueue(new Callback<List<Reserva>>() {
                    @Override
                    public void onResponse(@NonNull Call<List<Reserva>> call,
                                           @NonNull Response<List<Reserva>> response) {
                        progress.setVisibility(View.GONE);
                        if (response.isSuccessful() && response.body() != null) {
                            datos.clear();
                            datos.addAll(response.body());
                            adapter.notifyDataSetChanged();
                            txtEstado.setText(datos.isEmpty()
                                    ? "No hay reservas con ese filtro."
                                    : "Reservas encontradas: " + datos.size());
                        } else {
                            txtEstado.setText(ApiError.mensaje(response));
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<List<Reserva>> call,
                                          @NonNull Throwable t) {
                        progress.setVisibility(View.GONE);
                        txtEstado.setText(ApiError.mensaje(t));
                    }
                });
    }

    private void gestionarReserva(Reserva reserva) {
        final List<String> opciones = new ArrayList<>();
        final List<String> claves = new ArrayList<>();

        if (reserva.estaPendiente()) {
            opciones.add("Confirmar reserva");
            claves.add("confirmado");
        }
        if (reserva.estaConfirmada()) {
            opciones.add("Marcar como completada");
            claves.add("completada");
        }
        if (!reserva.estaCerrada()) {
            opciones.add("Cancelar reserva");
            claves.add("cancelada");
        }

        if (opciones.isEmpty()) {
            Toast.makeText(this, "Esta reserva ya esta cerrada.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Reserva de " + reserva.getUsuarioNombre())
                .setItems(opciones.toArray(new String[0]), (dialogo, indice) ->
                        cambiarEstado(reserva, claves.get(indice)))
                .setNegativeButton("Cerrar", null)
                .show();
    }

    private void cambiarEstado(Reserva reserva, String nuevoEstado) {
        progress.setVisibility(View.VISIBLE);
        ApiClient.getApiService()
                .actualizarReserva(
                        reserva.getId(),
                        ActualizarReserva.estado(nuevoEstado)
                )
                .enqueue(new Callback<Reserva>() {
                    @Override
                    public void onResponse(@NonNull Call<Reserva> call,
                                           @NonNull Response<Reserva> response) {
                        progress.setVisibility(View.GONE);
                        if (response.isSuccessful()) {
                            Toast.makeText(AdminTurnosActivity.this,
                                    "Reserva actualizada.", Toast.LENGTH_SHORT).show();
                            cargarReservas();
                        } else {
                            Toast.makeText(AdminTurnosActivity.this,
                                    ApiError.mensaje(response), Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Reserva> call,
                                          @NonNull Throwable t) {
                        progress.setVisibility(View.GONE);
                        Toast.makeText(AdminTurnosActivity.this,
                                ApiError.mensaje(t), Toast.LENGTH_LONG).show();
                    }
                });
    }

    public interface OnGestionar {
        void gestionar(Reserva reserva);
    }

    private static class ReservaAdminAdapter
            extends RecyclerView.Adapter<ReservaAdminAdapter.VH> {

        private final List<Reserva> items;
        private final OnGestionar listener;

        ReservaAdminAdapter(List<Reserva> items, OnGestionar listener) {
            this.items = items;
            this.listener = listener;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_turno_admin, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            Reserva r = items.get(position);
            holder.servicio.setText(safe(r.getSalaNombre(), "Sala principal"));
            holder.cliente.setText("Cliente: " + safe(r.getUsuarioNombre(), "")
                    + " (@" + safe(r.getUsuarioUsername(), "") + ")");
            holder.fecha.setText(safe(r.getFecha(), "") + "  "
                    + safe(r.getHoraInicio(), "") + " - " + safe(r.getHoraFin(), "")
                    + (r.getMotivo() == null || r.getMotivo().isEmpty()
                    ? "" : "  -  " + r.getMotivo()));
            holder.profesional.setText("Reserva N. " + r.getId());
            holder.estado.setText("Estado: " + safe(r.getEstado(), ""));
            holder.btnGestionar.setOnClickListener(v -> listener.gestionar(r));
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
            Button btnGestionar;

            VH(@NonNull View itemView) {
                super(itemView);
                servicio = itemView.findViewById(R.id.txtAdminServicio);
                cliente = itemView.findViewById(R.id.txtAdminCliente);
                fecha = itemView.findViewById(R.id.txtAdminFecha);
                profesional = itemView.findViewById(R.id.txtAdminProfesional);
                estado = itemView.findViewById(R.id.txtAdminEstado);
                btnGestionar = itemView.findViewById(R.id.btnGestionarTurno);
            }
        }
    }
}
