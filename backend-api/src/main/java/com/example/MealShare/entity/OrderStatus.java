package com.example.MealShare.entity;

// an order starts active, then the customer marks it received or cancels it
public enum OrderStatus {
    ACTIVE("Active"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled");

    private final String label;

    OrderStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}