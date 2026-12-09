package com.smartbooking.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.smartbooking.app.api.ApiClientV2;
import com.smartbooking.app.api.ApiError;
import com.smartbooking.app.data.SessionManager;
import com.smartbooking.app.model.RegistroRequest;
import com.smartbooking.app.model.RespuestaAuth;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegistroActivity extends AppCompatActivity {

    private EditText edtUsuario, edtNombre, edtTelefono, edtPassword;
    private Button btnCrear;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        edtUsuario = findViewById(R.id.edtRegUsuario);
        edtNombre = findViewById(R.id.edtRegNombre);
        edtTelefono = findViewById(R.id.edtRegTelefono);
        edtPassword = findViewById(R.id.edtRegPassword);
        btnCrear = findViewById(R.id.btnCrearCuenta);
        progress = findViewById(R.id.progressRegistro);

        btnCrear.setOnClickListener(v -> registrar());
        findViewById(R.id.btnVolverLogin).setOnClickListener(v -> finish());
    }

    private void registrar() {
        String usuario = edtUsuario.getText().toString().trim();
        String nombre = edtNombre.getText().toString().trim();
        String telefono = edtTelefono.getText().toString().trim();
        String password = edtPassword.getText().toString();

        if (usuario.length() < 3) {
            Toast.makeText(this, "El usuario debe tener al menos 3 caracteres",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        if (password.length() < 6) {
            Toast.makeText(this, "La contrasena debe tener al menos 6 caracteres",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        if (nombre.isEmpty()) {
            Toast.makeText(this, "Ingresa tu nombre", Toast.LENGTH_SHORT).show();
            return;
        }

        progress.setVisibility(View.VISIBLE);
        btnCrear.setEnabled(false);

        ApiClientV2.getApiService()
                .registro(new RegistroRequest(usuario, password, nombre, telefono))
                .enqueue(new Callback<RespuestaAuth>() {
                    @Override
                    public void onResponse(@NonNull Call<RespuestaAuth> call,
                                           @NonNull Response<RespuestaAuth> response) {
                        progress.setVisibility(View.GONE);
                        btnCrear.setEnabled(true);
                        if (response.isSuccessful() && response.body() != null
                                && response.body().getToken() != null) {
                            RespuestaAuth auth = response.body();
                            SessionManager.get(RegistroActivity.this)
                                    .guardarSesion(auth.getToken(), auth.getUsuario());
                            ApiClientV2.setToken(auth.getToken());
                            Toast.makeText(RegistroActivity.this,
                                    "Cuenta creada. Ya podes reservar turnos.",
                                    Toast.LENGTH_LONG).show();
                            setResult(Activity.RESULT_OK);
                            startActivity(new Intent(RegistroActivity.this, MainActivity.class)
                                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                                            | Intent.FLAG_ACTIVITY_NEW_TASK));
                            finish();
                        } else {
                            Toast.makeText(RegistroActivity.this,
                                    ApiError.mensaje(response), Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<RespuestaAuth> call,
                                          @NonNull Throwable t) {
                        progress.setVisibility(View.GONE);
                        btnCrear.setEnabled(true);
                        Toast.makeText(RegistroActivity.this,
                                "No se pudo conectar al servidor.", Toast.LENGTH_LONG).show();
                    }
                });
    }
}
