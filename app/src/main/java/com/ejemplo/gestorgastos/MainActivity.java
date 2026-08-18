package com.ejemplo.gestorgastos;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import com.ejemplo.gestorgastos.adapters.TransaccionAdapter;
import com.ejemplo.gestorgastos.models.Transaccion;
import com.ejemplo.gestorgastos.views.FormularioActivity; // <- Importación agregada

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TransaccionAdapter adapter;
    private List<Transaccion> listaTransacciones;
    private FirebaseFirestore db;
    private ListenerRegistration listenerRegistration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        listaTransacciones = new ArrayList<>();
        adapter = new TransaccionAdapter(listaTransacciones, new TransaccionAdapter.OnItemClickListener() {
            @Override
            public void onEdit(Transaccion transaccion) {
                Intent intent = new Intent(MainActivity.this, FormularioActivity.class);
                intent.putExtra("id", transaccion.getId());
                intent.putExtra("concepto", transaccion.getConcepto());
                intent.putExtra("monto", transaccion.getMonto());
                intent.putExtra("tipo", transaccion.getTipo());
                startActivity(intent);
            }

            @Override
            public void onDelete(Transaccion transaccion) {
                db.collection("transacciones").document(transaccion.getId()).delete()
                        .addOnSuccessListener(aVoid -> Toast.makeText(MainActivity.this, "Eliminado correctamente", Toast.LENGTH_SHORT).show());
            }
        });
        recyclerView.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fabAgregar);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, FormularioActivity.class);
            startActivity(intent);
        });

        escucharTransaccionesEnTiempoReal();
    }

    private void escucharTransaccionesEnTiempoReal() {
        listenerRegistration = db.collection("transacciones")
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Error de sincronización", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    listaTransacciones.clear();
                    if (value != null) {
                        for (QueryDocumentSnapshot doc : value) {
                            Transaccion t = doc.toObject(Transaccion.class);
                            t.setId(doc.getId());
                            listaTransacciones.add(t);
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (listenerRegistration != null) {
            listenerRegistration.remove();
        }
    }
}