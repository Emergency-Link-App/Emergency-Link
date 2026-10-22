package com.example.emergencylink.objects;

public enum IncidentPriority implements DisplayableEnum{
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
    CRITICAL("Critical");

    private final String displayValue;

    private IncidentPriority(String displayValue) {
        this.displayValue = displayValue;
    }
    public String getDisplayValue() {
        return displayValue;
    }
}
