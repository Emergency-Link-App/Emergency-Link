package com.example.emergencylink.objects;

/**
 * The current status of the first responder
 * <p>Available - ready to be deployed
 * <p>Responding - out responding to call
 * <p>Unavailable - unable to take a call
 */

//Keeping consistency by using displayableEnum
public enum CallStatus implements DisplayableEnum {
    Available("Available"),
    Responding("Responding"),
    Unavailable("Unavailable");

    private final String displayValue;

    CallStatus(String displayValue) {
        this.displayValue = displayValue;
    }

    @Override
    public String getDisplayValue() {
        return displayValue;
    }
}