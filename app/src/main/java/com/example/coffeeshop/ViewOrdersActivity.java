package com.example.coffeeshop;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

public class ViewOrdersActivity extends AppCompatActivity {

    private ListView ordersListView;
    private DatabaseReference databaseOrders;
    private List<DataSnapshot> ordersList;

    private OrderAdapter adapter;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_orders);

        ordersListView = findViewById(R.id.ordersListView);
        databaseOrders = FirebaseDatabase.getInstance().getReference("orders");
        ordersList = new ArrayList<>();

        adapter = new OrderAdapter(this,ordersList);
        ordersListView.setAdapter(adapter);
    }

    @Override
    protected void onStart() {
        super.onStart();

        // Listen to database variations
        databaseOrders.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                ordersList.clear();
                for (DataSnapshot postSnapshot : dataSnapshot.getChildren()) {
                    Order order = postSnapshot.getValue(Order.class);
                    if (order != null) {
                        String summary = "Customer: " + order.customerName +
                                "\nQuantity: " + order.quantity +
                                "\nToppings: " + order.toppings.toString();
                        ordersList.add(postSnapshot);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(ViewOrdersActivity.this, "Error: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private class OrderAdapter extends ArrayAdapter<DataSnapshot> {
        public OrderAdapter(Context context, List<DataSnapshot> objects) {
            super(context, R.layout.activity_item, objects);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.activity_item, parent, false);
            }

            // Get the raw data snapshot for this specific list row position
            DataSnapshot snapshot = getItem(position);

            // Link your layout view items from activity_item.xml
            TextView textCustomerName = convertView.findViewById(R.id.textCustomerName);
            TextView textQuantity = convertView.findViewById(R.id.textQuantity);
            TextView textToppings = convertView.findViewById(R.id.textToppings);

            if (snapshot != null) {
                // Pull values directly out of your Firebase database nodes
                String name = snapshot.child("customerName").getValue(String.class);
                String qty = String.valueOf(snapshot.child("quantity").getValue());

                Object toppingsValue = snapshot.child("toppings").getValue();
                String toppingsDisplay = "None";

                if (toppingsValue instanceof List) {
                    // If Firebase sent a list of toppings, combine them with a comma
                    List<?> toppingsList = (List<?>) toppingsValue;
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < toppingsList.size(); i++) {
                        if (toppingsList.get(i) != null) {
                            sb.append(toppingsList.get(i).toString());
                            if (i < toppingsList.size() - 1) {
                                sb.append(", ");
                            }
                        }
                    }
                    toppingsDisplay = sb.toString();
                } else if (toppingsValue instanceof String) {
                    // If it's just a single text item, use it directly
                    toppingsDisplay = (String) toppingsValue;
                }

                // 2. Populate your layout fields safely
                textCustomerName.setText(name != null ? name : "Unknown");
                textQuantity.setText("Qty: " + (qty != null ? qty : "1"));
                textToppings.setText(toppingsDisplay);}

            // THIS IS THE CRITICAL LINE AND CLOSING BRACE YOU ARE MISSING:
            return convertView;
        }
    }
}