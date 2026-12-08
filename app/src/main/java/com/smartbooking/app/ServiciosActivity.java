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
import com.smartbooking.app.data.DatosRespaldo;
import com.smartbooking.app.model.Servicio;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ServiciosActivity extends AppCompatActivity {

    private RecyclerView recycler;
    private TextView txtEstado;
    private ServicioAdapter adapter;
    private final List<Servicio> datos = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_servicios);

        // Mantiene la pantalla encendida mientras la app esta visible.
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        recycler = findViewById(R.id.recyclerServicios);
        txtEstado = findViewById(R.id.txtEstadoServicios);

        adapter = new ServicioAdapter(datos);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        cargarServicios();
    }

    private void cargarServicios() {
        txtEstado.setText("Cargando servicios...");
        ApiClient.getApiService().obtenerServicios().enqueue(new Callback<List<Servicio>>() {
            @Override
            public void onResponse(@NonNull Call<List<Servicio>> call,
                                   @NonNull Response<List<Servicio>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    datos.clear();
                    datos.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    txtEstado.setText("Servicios cargados desde el servidor");
                } else {
                    mostrarRespaldo("Sin datos del servidor. Mostrando datos de ejemplo.");
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Servicio>> call, @NonNull Throwable t) {
                mostrarRespaldo("No se pudo conectar al servidor. Mostrando datos de ejemplo.");
            }
        });
    }

    private void mostrarRespaldo(String mensaje) {
        datos.clear();
        datos.addAll(DatosRespaldo.servicios());
        adapter.notifyDataSetChanged();
        txtEstado.setText(mensaje);
    }

    // --- Adapter interno ---
    private static class ServicioAdapter extends RecyclerView.Adapter<ServicioAdapter.VH> {
        private final List<Servicio> items;

        ServicioAdapter(List<Servicio> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_servicio, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            Servicio s = items.get(position);
            holder.nombre.setText(s.getNombre());
            String detalle = String.format(Locale.getDefault(),
                    "%d min  -  $%.0f%n%s",
                    s.getDuracionMin(), s.getPrecio(),
                    s.getDescripcion() == null ? "" : s.getDescripcion());
            holder.detalle.setText(detalle);
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            TextView nombre;
            TextView detalle;

            VH(@NonNull View itemView) {
                super(itemView);
                nombre = itemView.findViewById(R.id.txtNombreServicio);
                detalle = itemView.findViewById(R.id.txtDetalleServicio);
            }
        }
    }
}
