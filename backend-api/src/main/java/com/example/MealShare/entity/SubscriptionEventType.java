package com.example.MealShare.entity;

// what a customer did to a subscription; each one shows up in the cook's activity feed
public enum SubscriptionEventType {
    SUBSCRIBED("Subscribed", "subscribed to"),
    EDITED("Edited", "changed their subscription to"),
    CANCELLED("Cancelled", "cancelled their subscription to");

    private final String label;
    private final String phrase;

    SubscriptionEventType(String label, String phrase) {
        this.label = label;
        this.phrase = phrase;
    }

    public String getLabel() {
        return label;
    }

    public String getPhrase() {
        return phrase;
    }
}
