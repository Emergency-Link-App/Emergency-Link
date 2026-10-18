package com.example.emergencylink.Exceptions;

public class InvalidIncidentPriority extends RuntimeException {
    public InvalidIncidentPriority() {
        super("Incident Priority is required.");
    }
}