package com.example.MealShare.entity;

// a subscription is active until the customer cancels it
public enum SubscriptionStatus {
    ACTIVE("Active"),
    CANCELLED("Cancelled");

    private final String label;

    SubscriptionStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
