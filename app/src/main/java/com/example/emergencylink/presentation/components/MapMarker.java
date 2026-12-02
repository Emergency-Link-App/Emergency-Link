package com.example.emergencylink.presentation.components;

import com.example.emergencylink.objects.Coordinate;

/**
 * Stores the coordinates of an incident and it's ID.
 */
public class MapMarker {
    private final int incidentId;
    private final Coordinate coordinate;

    public MapMarker(int incidentId, Coordinate coordinate){
        this.incidentId = incidentId;
        this.coordinate = coordinate;
    }

    public Coordinate getCoordinate() {
        return coordinate;
    }

    public int getIncidentId() {
        return incidentId;
    }
}
