
package com.example.emergencylink.presentation.viewModels;

import com.example.emergencylink.objects.Incident;

public class IncidentListItem {

    private final Incident incident;
    private final String responderNames;

    public IncidentListItem(
            Incident incident,
            String responderNames) {
        this.incident = incident;
        this.responderNames = responderNames;
    }

    public Incident getIncident() {
        return incident;
    }

    public String getResponderNames() {
        return responderNames;
    }
}

