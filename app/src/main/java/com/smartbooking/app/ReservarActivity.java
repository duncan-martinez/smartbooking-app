package com.smartbooking.app;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.smartbooking.app.api.ApiClient;
import com.smartbooking.app.data.DatosRespaldo;
import com.smartbooking.app.model.NuevoTurno;
import com.smartbooking.app.model.Servicio;
import com.smartbooking.app.model.Turno;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReservarActivity extends AppCompatActivity {

    private Spinner spinner;
    private EditText edtCliente, edtFecha, edtHora, edtMotivo;
    private Button btnConfirmar;
    private ProgressBar progress;
    private final List<Servicio> servicios = new ArrayList<>();
    private ArrayAdapter<Servicio> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservar);

        // Mantiene la pantalla encendida mientras la app esta visible.
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        spinner = findViewById(R.id.spinnerServicios);
        edtCliente = findViewById(R.id.edtCliente);
        edtFecha = findViewById(R.id.edtFecha);
        edtHora = findViewById(R.id.edtHora);
        edtMotivo = findViewById(R.id.edtMotivo);
        btnConfirmar = findViewById(R.id.btnConfirmarReserva);
        progress = findViewById(R.id.progressReserva);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, servicios);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        cargarServiciosSpinner();

        btnConfirmar.setOnClickListener(v -> confirmarReserva());
    }

    private void cargarServiciosSpinner() {
        ApiClient.getApiService().obtenerServicios().enqueue(new Callback<List<Servicio>>() {
            @Override
            public void onResponse(@NonNull Call<List<Servicio>> call,
                                   @NonNull Response<List<Servicio>> response) {
                List<Servicio> lista;
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    lista = response.body();
                } else {
                    lista = DatosRespaldo.servicios();
                }
                aplicarServicios(lista);
            }

            @Override
            public void onFailure(@NonNull Call<List<Servicio>> call, @NonNull Throwable t) {
                aplicarServicios(DatosRespaldo.servicios());
            }
        });
    }

    private void aplicarServicios(List<Servicio> lista) {
        servicios.clear();
        servicios.addAll(lista);
        adapter.notifyDataSetChanged();
    }

    private void confirmarReserva() {
        String cliente = edtCliente.getText().toString().trim();
        String fecha = edtFecha.getText().toString().trim();
        String hora = edtHora.getText().toString().trim();
        String motivo = edtMotivo.getText().toString().trim();

        if (cliente.isEmpty() || fecha.isEmpty() || hora.isEmpty()) {
            Toast.makeText(this, "Completa nombre, fecha y hora", Toast.LENGTH_SHORT).show();
            return;
        }

        Integer servicioId = null;
        if (!servicios.isEmpty() && spinner.getSelectedItemPosition() >= 0) {
            servicioId = servicios.get(spinner.getSelectedItemPosition()).getId();
        }

        NuevoTurno nuevo = new NuevoTurno(cliente, fecha, hora, servicioId, motivo);

        progress.setVisibility(View.VISIBLE);
        btnConfirmar.setEnabled(false);

        ApiClient.getApiService().crearTurno(nuevo).enqueue(new Callback<Turno>() {
            @Override
            public void onResponse(@NonNull Call<Turno> call, @NonNull Response<Turno> response) {
                progress.setVisibility(View.GONE);
                btnConfirmar.setEnabled(true);
                if (response.isSuccessful()) {
                    Toast.makeText(ReservarActivity.this,
                            "Turno reservado con exito!", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Toast.makeText(ReservarActivity.this,
                            "No se pudo crear el turno (codigo " + response.code() + ")",
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Turno> call, @NonNull Throwable t) {
                progress.setVisibility(View.GONE);
                btnConfirmar.setEnabled(true);
                Toast.makeText(ReservarActivity.this,
                        "No se pudo conectar al servidor. Asegurate de que este encendido.",
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}
