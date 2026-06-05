package com.example.coffeeshop;

import java.util.List;

public class Order {
    public String orderId;
    public String customerName;
    public int quantity;
    public List<String> toppings;

    // Required empty constructor for Firebase
    public Order() {}

    public Order(String orderId, String customerName, int quantity, List<String> toppings) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.quantity = quantity;
        this.toppings = toppings;
    }
}

