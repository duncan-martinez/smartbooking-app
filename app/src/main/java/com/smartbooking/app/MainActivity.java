package com.example.smartbooking;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnReservar = findViewById(R.id.btnReservar);
        Button btnMisTurnos = findViewById(R.id.btnMisTurnos);

        btnReservar.setOnClickListener(v ->
                Toast.makeText(this, "Reservar Turno - Proximamente", Toast.LENGTH_SHORT).show());

        btnMisTurnos.setOnClickListener(v ->
                Toast.makeText(this, "Mis Turnos - Proximamente", Toast.LENGTH_SHORT).show());
    }
}