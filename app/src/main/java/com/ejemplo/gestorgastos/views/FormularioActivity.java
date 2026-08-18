package com.ejemplo.gestorgastos.views;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.FirebaseFirestore;
import com.ejemplo.gestorgastos.R;
import java.util.HashMap;
import java.util.Map;

public class FormularioActivity extends AppCompatActivity {

    private TextInputLayout layoutConcepto, layoutMonto;
    private TextInputEditText etConcepto, etMonto;
    private RadioButton rbIngreso, rbGasto;
    private Button btnGuardar;
    private FirebaseFirestore db;
    private String idTransaccion = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formulario);

        db = FirebaseFirestore.getInstance();

        layoutConcepto = findViewById(R.id.layoutConcepto);
        layoutMonto = findViewById(R.id.layoutMonto);
        etConcepto = findViewById(R.id.etConcepto);
        etMonto = findViewById(R.id.etMonto);
        rbIngreso = findViewById(R.id.rbIngreso);
        rbGasto = findViewById(R.id.rbGasto);
        btnGuardar = findViewById(R.id.btnGuardar);

        // Si recibimos un ID por Intent, estamos EDITANDO
        if (getIntent().hasExtra("id")) {
            idTransaccion = getIntent().getStringExtra("id");
            etConcepto.setText(getIntent().getStringExtra("concepto"));
            etMonto.setText(String.valueOf(getIntent().getDoubleExtra("monto", 0)));
            if ("Gasto".equals(getIntent().getStringExtra("tipo"))) {
                rbGasto.setChecked(true);
            }
        }

        // Validación en tiempo real (TextWatcher)
        etMonto.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!s.toString().isEmpty()) {
                    try {
                        double valor = Double.parseDouble(s.toString());
                        if (valor <= 0) {
                            layoutMonto.setError("El monto debe ser mayor a $0");
                        } else {
                            layoutMonto.setError(null);
                        }
                    } catch (NumberFormatException e) {
                        layoutMonto.setError("Monto inválido");
                    }
                } else {
                    layoutMonto.setError(null);
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        btnGuardar.setOnClickListener(v -> guardarTransaccion());
    }

    private void guardarTransaccion() {
        String concepto = etConcepto.getText().toString().trim();
        String montoStr = etMonto.getText().toString().trim();

        // Validaciones obligatorias
        if (concepto.isEmpty()) {
            layoutConcepto.setError("El concepto es obligatorio");
            return;
        } else {
            layoutConcepto.setError(null);
        }

        if (montoStr.isEmpty()) {
            layoutMonto.setError("El monto es obligatorio");
            return;
        }

        double monto = Double.parseDouble(montoStr);
        if (monto <= 0) {
            layoutMonto.setError("El monto debe ser mayor a $0");
            return;
        }

        String tipo = rbIngreso.isChecked() ? "Ingreso" : "Gasto";

        // Prevenir doble envío deshabilitando el botón
        btnGuardar.setEnabled(false);

        Map<String, Object> datos = new HashMap<>();
        datos.put("concepto", concepto);
        datos.put("monto", monto);
        datos.put("tipo", tipo);

        if (idTransaccion == null) {
            // Guardar nuevo (CREATE)
            db.collection("transacciones").add(datos)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(this, "Transacción guardada", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        btnGuardar.setEnabled(true);
                        Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
                    });
        } else {
            // Editar existente (UPDATE)
            db.collection("transacciones").document(idTransaccion).set(datos)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Transacción actualizada", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        btnGuardar.setEnabled(true);
                        Toast.makeText(this, "Error al actualizar", Toast.LENGTH_SHORT).show();
                    });
        }
    }
}