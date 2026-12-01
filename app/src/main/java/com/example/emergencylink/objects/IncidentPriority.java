package com.example.emergencylink.objects;

public enum IncidentPriority implements DisplayableEnum{
    LOW("Low", 1),
    MEDIUM("Medium", 2),
    HIGH("High", 3),
    CRITICAL("Critical", 4);
    private final String displayValue;
    private final int level;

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

    private IncidentPriority(String displayValue, int level) {
        this.displayValue = displayValue;
        this.level = level;
    }

    public String getDisplayValue() {
        return displayValue;
    }
    public int getLevel() {
        return level;
    }
}
