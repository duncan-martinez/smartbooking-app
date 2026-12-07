package com.smartbooking.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnServicios = findViewById(R.id.btnServicios);
        Button btnReservar = findViewById(R.id.btnReservar);
        Button btnMisTurnos = findViewById(R.id.btnMisTurnos);

        btnServicios.setOnClickListener(v ->
                startActivity(new Intent(this, ServiciosActivity.class)));

        btnReservar.setOnClickListener(v ->
                startActivity(new Intent(this, ReservarActivity.class)));

        btnMisTurnos.setOnClickListener(v ->
                startActivity(new Intent(this, MisTurnosActivity.class)));
    }
}
