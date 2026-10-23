package com.example.emergencylink.presentation.viewModels;

import com.example.emergencylink.objects.Incident;

//To handle business exceptions
public class IncidentCreationResult {
    private final Incident incident;
    private final String errorMessage;

    private IncidentCreationResult(
            Incident incident, String errorMessage) {
        this.incident = incident;
        this.errorMessage = errorMessage;
    }

    public static IncidentCreationResult success(Incident incident) {
        return new IncidentCreationResult(incident, null);
    }

    public static IncidentCreationResult failure(String errorMessage) {
        return new IncidentCreationResult(null, errorMessage);
    }

    public boolean isSuccessful() {
        return incident != null;
    }

    public Incident getIncident() {
        return incident;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
