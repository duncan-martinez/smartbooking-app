package com.smartbooking.app;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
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
import com.smartbooking.app.model.NuevaReserva;
import com.smartbooking.app.model.Reserva;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Formulario de reserva de la sala unica: fecha + hora inicio + hora fin. */
public class ReservarActivity extends AppCompatActivity {

    private EditText edtCliente, edtFecha, edtHoraInicio, edtHoraFin, edtMotivo;
    private Button btnConfirmar;
    private ProgressBar progress;
    private final SimpleDateFormat formatoFecha =
            new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservar);

        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        SessionManager sesion = SessionManager.get(this);
        if (!sesion.haySesion()) {
            Toast.makeText(this, "Inicia sesion para reservar", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        edtCliente = findViewById(R.id.edtCliente);
        edtFecha = findViewById(R.id.edtFecha);
        edtHoraInicio = findViewById(R.id.edtHoraInicio);
        edtHoraFin = findViewById(R.id.edtHoraFin);
        edtMotivo = findViewById(R.id.edtMotivo);
        btnConfirmar = findViewById(R.id.btnConfirmarReserva);
        progress = findViewById(R.id.progressReserva);

        edtCliente.setText(sesion.getNombre());
        edtCliente.setEnabled(false);

        edtFecha.setFocusable(false);
        edtFecha.setOnClickListener(v -> elegirFecha());
        edtHoraInicio.setFocusable(false);
        edtHoraInicio.setOnClickListener(v -> elegirHora(edtHoraInicio));
        edtHoraFin.setFocusable(false);
        edtHoraFin.setOnClickListener(v -> elegirHora(edtHoraFin));

        btnConfirmar.setOnClickListener(v -> confirmarReserva());
    }

    private void elegirFecha() {
        Calendar calendario = Calendar.getInstance();
        DatePickerDialog dialogo = new DatePickerDialog(
                this,
                (view, anio, mes, dia) -> {
                    Calendar elegido = Calendar.getInstance();
                    elegido.set(anio, mes, dia);
                    edtFecha.setText(formatoFecha.format(elegido.getTime()));
                    edtHoraInicio.setText("");
                    edtHoraFin.setText("");
                },
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)
        );
        dialogo.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialogo.show();
    }

    private void elegirHora(EditText destino) {
        Calendar ahora = Calendar.getInstance();
        new TimePickerDialog(
                this,
                (view, hora, minuto) -> destino.setText(
                        String.format(Locale.US, "%02d:%02d", hora, minuto)
                ),
                ahora.get(Calendar.HOUR_OF_DAY),
                ahora.get(Calendar.MINUTE),
                true
        ).show();
    }

    private void confirmarReserva() {
        String fecha = edtFecha.getText().toString().trim();
        String inicio = edtHoraInicio.getText().toString().trim();
        String fin = edtHoraFin.getText().toString().trim();
        String motivo = edtMotivo.getText().toString().trim();

        if (fecha.isEmpty() || inicio.isEmpty() || fin.isEmpty()) {
            Toast.makeText(this, "Elegi fecha, hora de inicio y hora de fin",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        if (fin.compareTo(inicio) <= 0) {
            Toast.makeText(this, "La hora de fin debe ser posterior a la de inicio",
                    Toast.LENGTH_LONG).show();
            return;
        }

        progress.setVisibility(View.VISIBLE);
        btnConfirmar.setEnabled(false);

        ApiClient.getApiService()
                .crearReserva(new NuevaReserva(fecha, inicio, fin, motivo))
                .enqueue(new Callback<Reserva>() {
                    @Override
                    public void onResponse(@NonNull Call<Reserva> call,
                                           @NonNull Response<Reserva> response) {
                        progress.setVisibility(View.GONE);
                        btnConfirmar.setEnabled(true);
                        if (response.isSuccessful()) {
                            Toast.makeText(ReservarActivity.this,
                                    "Reserva creada. Queda pendiente de confirmacion.",
                                    Toast.LENGTH_LONG).show();
                            finish();
                        } else if (ApiError.esSesionVencida(response)) {
                            SessionManager.get(ReservarActivity.this).cerrarSesion();
                            startActivity(new Intent(ReservarActivity.this, LoginActivity.class));
                            finish();
                        } else {
                            Toast.makeText(ReservarActivity.this,
                                    ApiError.mensaje(response), Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Reserva> call, @NonNull Throwable t) {
                        progress.setVisibility(View.GONE);
                        btnConfirmar.setEnabled(true);
                        Toast.makeText(ReservarActivity.this,
                                ApiError.mensaje(t), Toast.LENGTH_LONG).show();
                    }
                });
    }
}
