package com.example.inventariodani;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity {

    EditText etNombre, etCantidad;
    Button btnGuardar;
    TextView tvProductos;

    DatabaseReference database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etNombre = findViewById(R.id.etNombre);
        etCantidad = findViewById(R.id.etCantidad);
        btnGuardar = findViewById(R.id.btnGuardar);
        tvProductos = findViewById(R.id.tvProductos);

        // Referencia a Firebase
        database = FirebaseDatabase.getInstance().getReference("productos");

        // GUARDAR O ACTUALIZAR PRODUCTO
        btnGuardar.setOnClickListener(v -> {
            String nombre = etNombre.getText().toString().trim();
            String cantidad = etCantidad.getText().toString().trim();

            if (!nombre.isEmpty() && !cantidad.isEmpty()) {
                // El nombre del producto es la clave
                database.child(nombre).child("cantidad").setValue(cantidad);

                etNombre.setText("");
                etCantidad.setText("");
            }
        });

        // MOSTRAR INVENTARIO EN TIEMPO REAL
        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                StringBuilder lista = new StringBuilder();

                for (DataSnapshot producto : snapshot.getChildren()) {
                    String nombre = producto.getKey();
                    String cantidad = producto.child("cantidad").getValue(String.class);

                    lista.append(nombre)
                            .append(" - Cantidad: ")
                            .append(cantidad)
                            .append("\n");
                }

                tvProductos.setText(lista.toString());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }
}
