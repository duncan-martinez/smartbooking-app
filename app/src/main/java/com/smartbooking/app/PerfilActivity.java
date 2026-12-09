package com.smartbooking.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.smartbooking.app.api.ApiClientV2;
import com.smartbooking.app.api.ApiError;
import com.smartbooking.app.data.SessionManager;
import com.smartbooking.app.model.RespuestaSimple;
import com.smartbooking.app.model.Usuario;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PerfilActivity extends AppCompatActivity {

    private TextView txtNombre, txtUsuario, txtRol, txtTelefono;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        SessionManager sesion = SessionManager.get(this);
        if (!sesion.haySesion()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        ApiClientV2.setToken(sesion.getToken());

        txtNombre = findViewById(R.id.txtPerfilNombre);
        txtUsuario = findViewById(R.id.txtPerfilUsuario);
        txtRol = findViewById(R.id.txtPerfilRol);
        txtTelefono = findViewById(R.id.txtPerfilTelefono);
        progress = findViewById(R.id.progressPerfil);

        mostrar(sesion);

        findViewById(R.id.btnRecargarPerfil).setOnClickListener(v -> cargarPerfil());
        findViewById(R.id.btnCerrarSesion).setOnClickListener(v -> cerrarSesion());

        cargarPerfil();
    }

    private void mostrar(SessionManager sesion) {
        txtNombre.setText(sesion.getNombre());
        txtUsuario.setText("@" + sesion.getUsername());
        txtRol.setText("Rol: " + ("admin".equals(sesion.getRol()) ? "Administrador" : "Cliente"));
        String telefono = sesion.getTelefono();
        txtTelefono.setText("Telefono: " + (telefono == null || telefono.isEmpty() ? "-" : telefono));
    }

    private void cargarPerfil() {
        progress.setVisibility(View.VISIBLE);
        ApiClientV2.getApiService().perfil().enqueue(new Callback<Usuario>() {
            @Override
            public void onResponse(@NonNull Call<Usuario> call,
                                   @NonNull Response<Usuario> response) {
                progress.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    Usuario usuario = response.body();
                    SessionManager sesion = SessionManager.get(PerfilActivity.this);
                    sesion.guardarSesion(sesion.getToken(), usuario);
                    mostrar(sesion);
                } else {
                    Toast.makeText(PerfilActivity.this,
                            ApiError.mensaje(response), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Usuario> call, @NonNull Throwable t) {
                progress.setVisibility(View.GONE);
                Toast.makeText(PerfilActivity.this,
                        "No se pudo conectar al servidor.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void cerrarSesion() {
        progress.setVisibility(View.VISIBLE);
        ApiClientV2.getApiService().logout().enqueue(new Callback<RespuestaSimple>() {
            @Override
            public void onResponse(@NonNull Call<RespuestaSimple> call,
                                   @NonNull Response<RespuestaSimple> response) {
                terminarSesion();
            }

            @Override
            public void onFailure(@NonNull Call<RespuestaSimple> call, @NonNull Throwable t) {
                terminarSesion();
            }
        });
    }

    private void terminarSesion() {
        SessionManager.get(this).cerrarSesion();
        ApiClientV2.setToken(null);
        Toast.makeText(this, "Sesion cerrada", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK));
        finish();
    }
}
