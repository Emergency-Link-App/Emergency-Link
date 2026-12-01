package com.example.emergencylink.business.util;

import com.example.emergencylink.objects.Incident;

/**
 * Implemented by anything that wants to be told when an incident is saved or removed.
 */
public interface IncidentObserver {

    /**
     * Called after a new incident has been saved.
     * @param incident a copy of the saved incident, with its id and created/updated times set
     */
    void onIncidentAdded(Incident incident);

    /**
     * Called after an existing incident has been saved with changes. This includes status
     * changes and responders being assigned or removed.
     * @param incident a copy of the incident as it is now stored
     */
    void onIncidentUpdated(Incident incident);

    /**
     * Called after an incident has been deleted.
     * @param incidentId the id of the incident that no longer exists
     */
    void onIncidentDeleted(int incidentId);
}