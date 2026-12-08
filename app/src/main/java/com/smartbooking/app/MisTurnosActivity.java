package com.smartbooking.app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.smartbooking.app.api.ApiClient;
import com.smartbooking.app.model.Turno;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MisTurnosActivity extends AppCompatActivity {

    private RecyclerView recycler;
    private TextView txtEstado;
    private TurnoAdapter adapter;
    private final List<Turno> datos = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mis_turnos);

        // Mantiene la pantalla encendida mientras la app esta visible.
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        recycler = findViewById(R.id.recyclerTurnos);
        txtEstado = findViewById(R.id.txtEstadoTurnos);

        adapter = new TurnoAdapter(datos);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        cargarTurnos();
    }

    private void cargarTurnos() {
        txtEstado.setText("Cargando turnos...");
        ApiClient.getApiService().obtenerTurnos().enqueue(new Callback<List<Turno>>() {
            @Override
            public void onResponse(@NonNull Call<List<Turno>> call,
                                   @NonNull Response<List<Turno>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    datos.clear();
                    datos.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    if (datos.isEmpty()) {
                        txtEstado.setText("Todavia no hay turnos. Crea uno desde 'Reservar Turno'.");
                    } else {
                        txtEstado.setText("Turnos cargados desde el servidor");
                    }
                } else {
                    txtEstado.setText("Sin datos del servidor.");
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Turno>> call, @NonNull Throwable t) {
                txtEstado.setText("No se pudo conectar al servidor.");
            }
        });
    }

    // --- Adapter interno ---
    private static class TurnoAdapter extends RecyclerView.Adapter<TurnoAdapter.VH> {
        private final List<Turno> items;

        TurnoAdapter(List<Turno> items) {
            this.items = items;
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
            holder.cliente.setText("Cliente: " + t.getCliente());
            String fechaHora = safe(t.getFecha()) + "  " + safe(t.getHora());
            if (t.getMotivo() != null && !t.getMotivo().isEmpty()) {
                fechaHora += "  -  " + t.getMotivo();
            }
            holder.fecha.setText(fechaHora);
            holder.estado.setText("Estado: " + safe(t.getEstado()));
        }

        private String safe(String s) {
            return s == null ? "" : s;
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            TextView servicio;
            TextView cliente;
            TextView fecha;
            TextView estado;

            VH(@NonNull View itemView) {
                super(itemView);
                servicio = itemView.findViewById(R.id.txtServicioTurno);
                cliente = itemView.findViewById(R.id.txtClienteTurno);
                fecha = itemView.findViewById(R.id.txtFechaTurno);
                estado = itemView.findViewById(R.id.txtEstadoTurno);
            }
        }
    }
}
