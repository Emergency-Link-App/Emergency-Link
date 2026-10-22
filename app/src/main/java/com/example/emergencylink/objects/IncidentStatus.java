package com.example.emergencylink.objects;

public enum IncidentStatus implements DisplayableEnum{
    NEW("New"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved");

    private final String displayValue;

    private IncidentStatus(String displayValue) {
        this.displayValue = displayValue;
    }

    public String getDisplayValue() {
        return displayValue;
    }
}
