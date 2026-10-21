package com.example.emergencylink.objects;

/**
 * Stores a snapshot of an incident's state.
 * Used to restore an incident to a previous state.
 */
public class IncidentMemento{

    private final Incident savedIncident;

    public IncidentMemento(Incident incident) {
        this.savedIncident = new Incident(incident);
    }

    public Incident restore() {
        return new Incident(savedIncident);
    }
}
