package com.example.MealShare.entity;

// how often a meal plan delivers
public enum PlanFrequency {
    WEEKLY("Weekly"),
    BIWEEKLY("Every 2 weeks"),
    MONTHLY("Monthly");

    private final String label;

    PlanFrequency(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
