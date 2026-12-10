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

import com.smartbooking.app.api.ApiClient;
import com.smartbooking.app.api.ApiError;
import com.smartbooking.app.data.SessionManager;
import com.smartbooking.app.model.RefreshRequest;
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
        ApiClient.getApiService().perfil().enqueue(new Callback<Usuario>() {
            @Override
            public void onResponse(@NonNull Call<Usuario> call,
                                   @NonNull Response<Usuario> response) {
                progress.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    Usuario usuario = response.body();
                    SessionManager sesion = SessionManager.get(PerfilActivity.this);
                    sesion.guardarUsuario(usuario);
                    mostrar(sesion);
                } else if (ApiError.esSesionVencida(response)) {
                    terminarSesion();
                } else {
                    Toast.makeText(PerfilActivity.this,
                            ApiError.mensaje(response), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Usuario> call, @NonNull Throwable t) {
                progress.setVisibility(View.GONE);
                Toast.makeText(PerfilActivity.this,
                        ApiError.mensaje(t), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void cerrarSesion() {
        String refresh = SessionManager.get(this).getRefreshToken();
        if (refresh == null || refresh.isEmpty()) {
            terminarSesion();
            return;
        }
        progress.setVisibility(View.VISIBLE);
        ApiClient.getApiService().logout(new RefreshRequest(refresh))
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(@NonNull Call<Void> call,
                                           @NonNull Response<Void> response) {
                        terminarSesion();
                    }

                    @Override
                    public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                        terminarSesion();
                    }
                });
    }

    private void terminarSesion() {
        progress.setVisibility(View.GONE);
        SessionManager.get(this).cerrarSesion();
        Toast.makeText(this, "Sesion cerrada", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK));
        finish();
    }
}
