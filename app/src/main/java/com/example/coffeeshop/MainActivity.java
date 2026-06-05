package com.example.coffeeshop;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText etName;
    private TextView tvQuantity;
    private CheckBox cbSnacks, cbPancake, cbCookies, cbBread;
    private Button btnMinus, btnPlus, btnPlaceOrder, btnViewOrders;

    private int quantity = 1;
    private DatabaseReference databaseOrders;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Firebase
        databaseOrders = FirebaseDatabase.getInstance().getReference("orders");

        // Initialize Views
        etName = findViewById(R.id.etName);
        tvQuantity = findViewById(R.id.tvQuantity);
        cbSnacks = findViewById(R.id.cbSnacks);
        cbPancake = findViewById(R.id.cbPancake);
        cbCookies = findViewById(R.id.cbCookies);
        cbBread = findViewById(R.id.cbBread);
        btnMinus = findViewById(R.id.btnMinus);
        btnPlus = findViewById(R.id.btnPlus);
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder);
        btnViewOrders = findViewById(R.id.btnViewOrders);

        // Quantity Listeners
        btnPlus.setOnClickListener(v -> {
            quantity++;
            tvQuantity.setText(String.valueOf(quantity));
        });

        btnMinus.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                tvQuantity.setText(String.valueOf(quantity));
            }
        });

        // Place Order Listener
        btnPlaceOrder.setOnClickListener(v -> placeOrder());

        // Navigation Listener
        btnViewOrders.setOnClickListener(v -> {
            Intent intent= new Intent (MainActivity.this, ViewOrdersActivity.class);
            startActivity(intent);
        });
    }

    private void placeOrder() {
        String name = etName.getText().toString().trim();
        if (name.isEmpty()) {
            etName.setError("Name is required");
            return;
        }




        List<String> selectedToppings = new ArrayList<>();
        if (cbSnacks.isChecked()) selectedToppings.add("Snacks");
        if (cbPancake.isChecked()) selectedToppings.add("Pancake");
        if (cbCookies.isChecked()) selectedToppings.add("Cookies");
        if (cbBread.isChecked()) selectedToppings.add("Bread");

        // Generate unique key in Firebase
        String id = databaseOrders.push().getKey();
        Order order = new Order(id, name, quantity, selectedToppings);

        if (id != null) {
            databaseOrders.child(id).setValue(order)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(MainActivity.this, "Order Placed Successfully!", Toast.LENGTH_SHORT).show();
                        resetFields();
                    })
                    .addOnFailureListener(e -> Toast.makeText(MainActivity.this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        }
    }

    private void resetFields() {
        etName.setText("");
        quantity = 1;
        tvQuantity.setText("1");
        cbSnacks.setChecked(false);
        cbPancake.setChecked(false);
        cbCookies.setChecked(false);
        cbBread.setChecked(false);
    }
}