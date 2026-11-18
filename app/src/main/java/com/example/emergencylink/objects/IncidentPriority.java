package com.example.emergencylink.objects;

public enum IncidentPriority implements DisplayableEnum{
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
    CRITICAL("Critical");

    private final String displayValue;

    public String getColor(){
        String color;

        switch (this) {
            case CRITICAL: color = "#B71C1C";
                break;
            case HIGH: color = "#C62828";
                break;
            case MEDIUM: color = "#EF6C00";
                break;
            case LOW: color = "#2E7D32";
                break;
            default: color = "#63636A";
                break;
        }

        return color;
    }

    private IncidentPriority(String displayValue) {
        this.displayValue = displayValue;
    }
    public String getDisplayValue() {
        return displayValue;
    }
}
