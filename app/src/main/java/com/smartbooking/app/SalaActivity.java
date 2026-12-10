package com.smartbooking.app;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class SalaActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sala);
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        findViewById(R.id.btnVolverSala).setOnClickListener(v -> finish());
    }
}
