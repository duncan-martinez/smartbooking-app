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

import com.smartbooking.app.api.ApiClient;
import com.smartbooking.app.api.ApiError;
import com.smartbooking.app.data.SessionManager;
import com.smartbooking.app.model.AuthResponse;
import com.smartbooking.app.model.LoginRequest;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText edtUsuario, edtPassword;
    private Button btnIngresar;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        edtUsuario = findViewById(R.id.edtLoginUsuario);
        edtPassword = findViewById(R.id.edtLoginPassword);
        btnIngresar = findViewById(R.id.btnIngresar);
        progress = findViewById(R.id.progressLogin);

        btnIngresar.setOnClickListener(v -> ingresar());
        findViewById(R.id.btnIrRegistro).setOnClickListener(v ->
                startActivity(new Intent(this, RegistroActivity.class)));

        SessionManager sesion = SessionManager.get(this);
        if (sesion.haySesion()) {
            edtUsuario.setText(sesion.getUsername());
        }
    }

    private void ingresar() {
        String usuario = edtUsuario.getText().toString().trim();
        String password = edtPassword.getText().toString();

        if (usuario.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Ingresa usuario y contrasena", Toast.LENGTH_SHORT).show();
            return;
        }

        progress.setVisibility(View.VISIBLE);
        btnIngresar.setEnabled(false);

        ApiClient.getApiService()
                .login(new LoginRequest(usuario, password))
                .enqueue(new Callback<AuthResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<AuthResponse> call,
                                           @NonNull Response<AuthResponse> response) {
                        progress.setVisibility(View.GONE);
                        btnIngresar.setEnabled(true);
                        if (response.isSuccessful() && response.body() != null
                                && response.body().getAccess() != null) {
                            AuthResponse auth = response.body();
                            SessionManager.get(LoginActivity.this).guardarSesion(auth);
                            Toast.makeText(LoginActivity.this,
                                    "Bienvenido/a " + auth.getUsuario().getNombre(),
                                    Toast.LENGTH_SHORT).show();
                            setResult(Activity.RESULT_OK);
                            finish();
                        } else {
                            Toast.makeText(LoginActivity.this,
                                    ApiError.mensaje(response), Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<AuthResponse> call,
                                          @NonNull Throwable t) {
                        progress.setVisibility(View.GONE);
                        btnIngresar.setEnabled(true);
                        Toast.makeText(LoginActivity.this,
                                ApiError.mensaje(t), Toast.LENGTH_LONG).show();
                    }
                });
    }
}
