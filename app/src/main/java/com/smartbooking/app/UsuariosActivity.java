package com.smartbooking.app;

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
import com.smartbooking.app.model.Usuario;
import com.smartbooking.app.model.UsuarioAdminRequest;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Administracion basica de usuarios: listar y activar/desactivar cuentas. */
public class UsuariosActivity extends AppCompatActivity {

    private RecyclerView recycler;
    private TextView txtEstado;
    private UsuarioAdapter adapter;
    private final List<Usuario> datos = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_usuarios);

        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        SessionManager sesion = SessionManager.get(this);
        if (!sesion.haySesion() || !sesion.esAdmin()) {
            Toast.makeText(this, "Solo el administrador puede entrar aqui",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        recycler = findViewById(R.id.recyclerUsuarios);
        txtEstado = findViewById(R.id.txtEstadoUsuarios);
        adapter = new UsuarioAdapter(datos, this::confirmarCambioEstado);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);
        cargarUsuarios();
    }

    private void cargarUsuarios() {
        txtEstado.setText("Cargando usuarios...");
        ApiClient.getApiService().usuarios(null, null, null)
                .enqueue(new Callback<List<Usuario>>() {
                    @Override
                    public void onResponse(@NonNull Call<List<Usuario>> call,
                                           @NonNull Response<List<Usuario>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            datos.clear();
                            datos.addAll(response.body());
                            adapter.notifyDataSetChanged();
                            txtEstado.setText("Usuarios (" + datos.size() + ")");
                        } else {
                            txtEstado.setText(ApiError.mensaje(response));
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<List<Usuario>> call,
                                          @NonNull Throwable t) {
                        txtEstado.setText(ApiError.mensaje(t));
                    }
                });
    }

    private void confirmarCambioEstado(Usuario usuario) {
        boolean activar = !usuario.isActivo();
        new AlertDialog.Builder(this)
                .setTitle(activar ? "Activar usuario" : "Desactivar usuario")
                .setMessage("Queres " + (activar ? "activar" : "desactivar")
                        + " la cuenta de " + usuario.getUsername() + "?")
                .setPositiveButton("Si", (dialogo, which) ->
                        cambiarEstado(usuario, activar))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void cambiarEstado(Usuario usuario, boolean activar) {
        ApiClient.getApiService()
                .actualizarUsuario(
                        usuario.getId(),
                        UsuarioAdminRequest.activo(activar)
                )
                .enqueue(new Callback<Usuario>() {
                    @Override
                    public void onResponse(@NonNull Call<Usuario> call,
                                           @NonNull Response<Usuario> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(UsuariosActivity.this,
                                    "Usuario actualizado.", Toast.LENGTH_SHORT).show();
                            cargarUsuarios();
                        } else {
                            Toast.makeText(UsuariosActivity.this,
                                    ApiError.mensaje(response), Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Usuario> call,
                                          @NonNull Throwable t) {
                        Toast.makeText(UsuariosActivity.this,
                                ApiError.mensaje(t), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private static class UsuarioAdapter extends RecyclerView.Adapter<UsuarioAdapter.VH> {
        private final List<Usuario> items;
        private final java.util.function.Consumer<Usuario> listener;

        UsuarioAdapter(List<Usuario> items, java.util.function.Consumer<Usuario> listener) {
            this.items = items;
            this.listener = listener;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_usuario, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            Usuario u = items.get(position);
            holder.nombre.setText(safe(u.getNombre()));
            holder.detalle.setText("@" + safe(u.getUsername())
                    + "  -  " + ("admin".equals(u.getRol()) ? "Administrador" : "Cliente"));
            holder.estado.setText(u.isActivo() ? "Activo" : "Inactivo");
            holder.btnToggle.setText(u.isActivo() ? "Desactivar" : "Activar");
            holder.btnToggle.setOnClickListener(v -> listener.accept(u));
        }

        private static String safe(String valor) {
            return valor == null ? "" : valor;
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            TextView nombre;
            TextView detalle;
            TextView estado;
            Button btnToggle;

            VH(@NonNull View itemView) {
                super(itemView);
                nombre = itemView.findViewById(R.id.txtUsuarioNombre);
                detalle = itemView.findViewById(R.id.txtUsuarioDetalle);
                estado = itemView.findViewById(R.id.txtUsuarioEstado);
                btnToggle = itemView.findViewById(R.id.btnToggleUsuario);
            }
        }
    }
}
