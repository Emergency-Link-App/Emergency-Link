package com.example.emergencylink.objects;

import java.time.Instant;

/**
 * One entry in an incident's history: which action was taken, who took it, which incident it
 * affected, when it happened, and a description of the change.
 */
public class HistoryItem {
    private ActionType type;
    private int userId;
    private int incidentId;
    private Instant dateTime;
    private String description;
    public HistoryItem(ActionType type, int userId, int incidentId, Instant dateTime, String description){
        this.type = type;
        this.userId = userId;
        this.incidentId = incidentId;
        this.dateTime = dateTime;
        this.description = description;
    }

    public HistoryItem(HistoryItem other){
        this.type = other.type;
        this.userId = other.userId;
        this.incidentId = other.incidentId;
        this.dateTime = other.dateTime;
        this.description = other.description;
    }

    //Getters
    public ActionType getType(){return this.type;}

    public int getUserId(){ return this.userId;}

    public int getIncidentId(){ return this.incidentId;}

    public Instant getDateTime(){return this.dateTime;}
    public String getDescription(){return this.description;}
}