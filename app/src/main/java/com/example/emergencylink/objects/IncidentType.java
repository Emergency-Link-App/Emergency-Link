package com.example.emergencylink.objects;

public enum IncidentType implements DisplayableEnum{
    EMT("Emergency Medical Team"),
    FIRE("Fire"),
    POLICE("Police");

    private final String displayValue;

    private IncidentType(String displayValue) {
        this.displayValue = displayValue;
    }

    public String getDisplayValue() {
        return displayValue;
    }
}