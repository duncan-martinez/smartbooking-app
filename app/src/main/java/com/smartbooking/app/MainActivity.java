package com.smartbooking.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.smartbooking.app.api.ApiClientV2;
import com.smartbooking.app.data.SessionManager;

public class MainActivity extends AppCompatActivity {

    private TextView txtBienvenida;
    private Button btnSesion, btnAdminTurnos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Mantiene la pantalla encendida mientras la app esta visible.
        // Util para la demo: el emulador no se apaga solo.
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        txtBienvenida = findViewById(R.id.txtBienvenida);
        btnSesion = findViewById(R.id.btnSesion);
        btnAdminTurnos = findViewById(R.id.btnAdminTurnos);
        Button btnServicios = findViewById(R.id.btnServicios);
        Button btnReservar = findViewById(R.id.btnReservar);
        Button btnMisTurnos = findViewById(R.id.btnMisTurnos);

        btnSesion.setOnClickListener(v -> {
            SessionManager sesion = SessionManager.get(this);
            Class<?> destino = sesion.haySesion() ? PerfilActivity.class : LoginActivity.class;
            startActivity(new Intent(this, destino));
        });

        btnServicios.setOnClickListener(v ->
                startActivity(new Intent(this, ServiciosActivity.class)));

        btnReservar.setOnClickListener(v ->
                startActivity(new Intent(this, ReservarActivity.class)));

        btnMisTurnos.setOnClickListener(v ->
                startActivity(new Intent(this, MisTurnosActivity.class)));

        btnAdminTurnos.setOnClickListener(v ->
                startActivity(new Intent(this, AdminTurnosActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        SessionManager sesion = SessionManager.get(this);
        ApiClientV2.setToken(sesion.getToken());

        if (sesion.haySesion()) {
            String rol = sesion.esAdmin() ? " (administrador)" : "";
            txtBienvenida.setText("Hola, " + sesion.getNombre() + rol);
            btnSesion.setText("Mi Perfil");
        } else {
            txtBienvenida.setText("No iniciaste sesion");
            btnSesion.setText("Ingresar");
        }
        btnAdminTurnos.setVisibility(sesion.esAdmin() ? Button.VISIBLE : Button.GONE);
    }
}

