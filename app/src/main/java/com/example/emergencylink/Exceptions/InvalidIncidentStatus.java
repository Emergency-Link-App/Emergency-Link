package com.example.emergencylink.Exceptions;

public class InvalidIncidentStatus extends RuntimeException {
    public InvalidIncidentStatus() {
        super("Incident Status is required.");
    }
}
