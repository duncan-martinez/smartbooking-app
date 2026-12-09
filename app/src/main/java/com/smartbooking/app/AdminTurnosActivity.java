package com.smartbooking.app;

import android.content.Intent;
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

import com.smartbooking.app.api.ApiClientV2;
import com.smartbooking.app.api.ApiError;
import com.smartbooking.app.data.SessionManager;
import com.smartbooking.app.model.ActualizarTurno;
import com.smartbooking.app.model.Profesional;
import com.smartbooking.app.model.ResumenAdmin;
import com.smartbooking.app.model.Turno;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminTurnosActivity extends AppCompatActivity {

    private static final String[] ETIQUETAS = {
            "Pendientes", "Confirmados", "Completados", "Cancelados", "Todos"
    };
    private static final String[] VALORES = {
            "pendiente", "confirmado", "completado", "cancelado", null
    };

    private RecyclerView recycler;
    private TextView txtEstado, txtResumen;
    private ProgressBar progress;
    private Spinner spinnerFiltro;
    private TurnoAdminAdapter adapter;
    private final List<Turno> datos = new ArrayList<>();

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
        ApiClientV2.setToken(sesion.getToken());

        recycler = findViewById(R.id.recyclerAdmin);
        txtEstado = findViewById(R.id.txtEstadoAdmin);
        txtResumen = findViewById(R.id.txtResumenAdmin);
        progress = findViewById(R.id.progressAdmin);
        spinnerFiltro = findViewById(R.id.spinnerFiltroEstado);

        ArrayAdapter<String> filtro = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, ETIQUETAS);
        filtro.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFiltro.setAdapter(filtro);
        spinnerFiltro.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view,
                                       int position, long id) {
                cargarTurnos();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });

        adapter = new TurnoAdminAdapter(datos, this::gestionarTurno);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        cargarResumen();
        cargarTurnos();
    }

    private void cargarResumen() {
        ApiClientV2.getApiService().resumen().enqueue(new Callback<ResumenAdmin>() {
            @Override
            public void onResponse(@NonNull Call<ResumenAdmin> call,
                                   @NonNull Response<ResumenAdmin> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ResumenAdmin r = response.body();
                    txtResumen.setText("Pendientes: " + r.getPendientes()
                            + "  |  Confirmados: " + r.getConfirmados()
                            + "  |  Hoy: " + r.getHoy()
                            + "  |  Profesionales: " + r.getProfesionalesActivos());
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResumenAdmin> call, @NonNull Throwable t) {
                txtResumen.setText("No se pudo cargar el resumen.");
            }
        });
    }

    private void cargarTurnos() {
        if (adapter == null) {
            return;
        }
        String estado = VALORES[spinnerFiltro.getSelectedItemPosition()];
        progress.setVisibility(View.VISIBLE);
        txtEstado.setText("Cargando turnos...");
        ApiClientV2.getApiService().turnos(estado).enqueue(new Callback<List<Turno>>() {
            @Override
            public void onResponse(@NonNull Call<List<Turno>> call,
                                   @NonNull Response<List<Turno>> response) {
                progress.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    datos.clear();
                    datos.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    txtEstado.setText(datos.isEmpty()
                            ? "No hay turnos con ese filtro."
                            : "Turnos encontrados: " + datos.size());
                } else {
                    txtEstado.setText(ApiError.mensaje(response));
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Turno>> call, @NonNull Throwable t) {
                progress.setVisibility(View.GONE);
                txtEstado.setText("No se pudo conectar al servidor.");
            }
        });
    }

    private void gestionarTurno(Turno turno) {
        final List<String> opciones = new ArrayList<>();
        final List<String> claves = new ArrayList<>();

        if (turno.estaPendiente() || turno.estaConfirmado()) {
            opciones.add("Asignar profesional");
            claves.add("profesional");
        }
        if (turno.estaPendiente()) {
            opciones.add("Confirmar turno");
            claves.add("confirmado");
        }
        if (turno.estaConfirmado()) {
            opciones.add("Marcar como completado");
            claves.add("completado");
        }
        if (!turno.estaCancelado() && !turno.estaCompletado()) {
            opciones.add("Cancelar turno");
            claves.add("cancelado");
        }

        if (opciones.isEmpty()) {
            Toast.makeText(this, "Este turno ya esta cerrado.", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(turno.getServicioNombre() + " - " + turno.getCliente())
                .setItems(opciones.toArray(new String[0]), (dialogo, indice) -> {
                    String clave = claves.get(indice);
                    if ("profesional".equals(clave)) {
                        asignarProfesional(turno);
                    } else {
                        cambiarEstado(turno, clave);
                    }
                })
                .setNegativeButton("Cerrar", null)
                .show();
    }

    private void asignarProfesional(Turno turno) {
        progress.setVisibility(View.VISIBLE);
        ApiClientV2.getApiService()
                .profesionalesLibres(turno.getFecha(), turno.getHora(),
                        turno.getId(), turno.getServicio())
                .enqueue(new Callback<List<Profesional>>() {
                    @Override
                    public void onResponse(@NonNull Call<List<Profesional>> call,
                                           @NonNull Response<List<Profesional>> response) {
                        progress.setVisibility(View.GONE);
                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(AdminTurnosActivity.this,
                                    ApiError.mensaje(response), Toast.LENGTH_LONG).show();
                            return;
                        }
                        final List<Profesional> libres = response.body();
                        if (libres.isEmpty()) {
                            Toast.makeText(AdminTurnosActivity.this,
                                    "No hay profesionales libres en ese horario.",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }
                        String[] nombres = new String[libres.size()];
                        for (int i = 0; i < libres.size(); i++) {
                            nombres[i] = libres.get(i).toString();
                        }
                        new AlertDialog.Builder(AdminTurnosActivity.this)
                                .setTitle("Elegir profesional")
                                .setItems(nombres, (dialogo, indice) ->
                                        guardarProfesional(turno, libres.get(indice).getId()))
                                .setNegativeButton("Cancelar", null)
                                .show();
                    }

                    @Override
                    public void onFailure(@NonNull Call<List<Profesional>> call,
                                          @NonNull Throwable t) {
                        progress.setVisibility(View.GONE);
                        Toast.makeText(AdminTurnosActivity.this,
                                "No se pudo consultar profesionales.",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void guardarProfesional(Turno turno, Integer profesionalId) {
        progress.setVisibility(View.VISIBLE);
        ApiClientV2.getApiService()
                .actualizarTurno(turno.getId(), ActualizarTurno.profesional(profesionalId))
                .enqueue(new Callback<Turno>() {
                    @Override
                    public void onResponse(@NonNull Call<Turno> call,
                                           @NonNull Response<Turno> response) {
                        progress.setVisibility(View.GONE);
                        aplicarRespuesta(response, "Profesional asignado.");
                    }

                    @Override
                    public void onFailure(@NonNull Call<Turno> call, @NonNull Throwable t) {
                        progress.setVisibility(View.GONE);
                        Toast.makeText(AdminTurnosActivity.this,
                                "No se pudo conectar al servidor.", Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void cambiarEstado(Turno turno, String nuevoEstado) {
        progress.setVisibility(View.VISIBLE);
        ApiClientV2.getApiService()
                .actualizarTurno(turno.getId(), ActualizarTurno.estado(nuevoEstado))
                .enqueue(new Callback<Turno>() {
                    @Override
                    public void onResponse(@NonNull Call<Turno> call,
                                           @NonNull Response<Turno> response) {
                        progress.setVisibility(View.GONE);
                        aplicarRespuesta(response, "Turno actualizado.");
                    }

                    @Override
                    public void onFailure(@NonNull Call<Turno> call, @NonNull Throwable t) {
                        progress.setVisibility(View.GONE);
                        Toast.makeText(AdminTurnosActivity.this,
                                "No se pudo conectar al servidor.", Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void aplicarRespuesta(Response<Turno> response, String mensajeExito) {
        if (response.isSuccessful()) {
            Toast.makeText(this, mensajeExito, Toast.LENGTH_SHORT).show();
            cargarResumen();
            cargarTurnos();
        } else {
            Toast.makeText(this, ApiError.mensaje(response), Toast.LENGTH_LONG).show();
        }
    }



    public interface OnGestionar {
        void gestionar(Turno turno);
    }

    // --- Adapter interno ---
    private static class TurnoAdminAdapter
            extends RecyclerView.Adapter<TurnoAdminAdapter.VH> {

        private final List<Turno> items;
        private final OnGestionar listener;

        TurnoAdminAdapter(List<Turno> items, OnGestionar listener) {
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
            Turno t = items.get(position);
            holder.servicio.setText(t.getServicioNombre());
            holder.cliente.setText("Cliente: " + safe(t.getCliente()));
            holder.fecha.setText(safe(t.getFecha()) + "  " + safe(t.getHora())
                    + (t.getMotivo() == null || t.getMotivo().isEmpty()
                    ? "" : "  -  " + t.getMotivo()));
            String profesional = t.getProfesionalNombre();
            holder.profesional.setText("Profesional: "
                    + (profesional == null || profesional.isEmpty()
                    ? "sin asignar" : profesional));
            holder.estado.setText("Estado: " + safe(t.getEstado()));
            holder.btnGestionar.setOnClickListener(v -> listener.gestionar(t));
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

