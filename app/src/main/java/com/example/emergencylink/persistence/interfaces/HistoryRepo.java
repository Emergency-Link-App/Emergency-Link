package com.example.emergencylink.persistence.interfaces;

import com.example.emergencylink.objects.HistoryItem;

import java.util.ArrayList;

/**
 * Defines operations for storing and retrieving incident history.
 */
public interface HistoryRepo {

    /**
     * Adds a history item.
     *
     * @param historyItem the history item to add
     */
    public void add(HistoryItem historyItem);

    /**
     * Retrieves history items associated with an incident.
     *
     * @param incidentId the ID of the incident
     * @return a list of matching history items
     */
    public ArrayList<HistoryItem> getAllByIncidentId(int incidentId);
}