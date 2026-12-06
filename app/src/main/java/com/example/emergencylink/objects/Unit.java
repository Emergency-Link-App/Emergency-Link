package com.example.emergencylink.objects;

import android.telecom.Call;

import java.util.ArrayList;

/**
 * Represents a response unit, such as a fire engine or police patrol, that is registered at a
 * location and has first responders assigned to it. A unit has a type that matches the kind of
 * incident it handles.
 */
public class Unit {
    /** Id given to a unit that has not been saved yet. */
    public static final int NEW_ID = 0;
    private int id; //Id for Unit auto increment from db
    private String unitName;
    private IncidentType unitType;
    private String assignedLocation;
    private ArrayList<Integer> assignedResponders;
    private CallStatus callStatus;
    private boolean deleted; //soft delete: hidden from lists but kept for incidents that reference it

    //Constructors
    public Unit(){
        this.id=0;
        this.unitName = "";
        this.unitType = null;
        this.assignedLocation = "";
        this.assignedResponders = new ArrayList<>();
        this.callStatus = CallStatus.Available;
    }
    public Unit(int id, String unitName, IncidentType unitType, String assignedLocation, CallStatus callStatus){
        this.id = id;
        this.unitName = unitName;
        this.unitType = unitType;
        this.assignedLocation = assignedLocation;
        this.assignedResponders = new ArrayList<>();
        this.callStatus = callStatus;
    }

    /**
     * Copy constructor for unit class.
     * @param other unit to be copied
     */
    public Unit(Unit other){
        this.id = other.getId();
        this.unitName = other.getUnitName();
        this.unitType = other.getUnitType();
        this.assignedLocation = other.getAssignedLocation();
        this.assignedResponders = new ArrayList<>(other.getAssignedResponders());
        this.callStatus = other.getCallStatus();
        this.deleted = other.isDeleted();
    }

    //=============================================================
    //GETTERS
    //=============================================================
    public  int getId(){return id;}
    public String getUnitName(){return unitName;}
    public IncidentType getUnitType(){return unitType;}
    public String getAssignedLocation(){return assignedLocation;}
    public ArrayList<Integer> getAssignedResponders() {
        return new ArrayList<>(assignedResponders);
    }
    public CallStatus getCallStatus(){return this.callStatus;}
    public boolean isDeleted(){return this.deleted;}

    //=============================================================
    //SETTERS
    //=============================================================
    public void setId(int id){this.id = id;}
    public void setUnitName(String unitName){this.unitName = unitName;}
    public void setUnitType(IncidentType unitType){this.unitType = unitType;}
    public void setAssignedLocation(String assignedLocation){this.assignedLocation = assignedLocation;}
    public void setCallStatus(CallStatus callStatus){this.callStatus = callStatus;}
    public void setDeleted(boolean deleted){this.deleted = deleted;}

    /**
     * Assigns a first responder to this unit. A responder that is already assigned is not
     * added a second time.
     *
     * @param responder id of the first responder to assign
     * @throws IllegalArgumentException if the id is less than 1
     */
    public void addAssignedResponder(int responder) {
        if (responder < 1 ) {throw new IllegalArgumentException("First responder id is not valid");}

        if (!assignedResponders.contains(responder)) {assignedResponders.add(responder);}
    }

    /**
     * Assigns several first responders to this unit, skipping any already assigned.
     *
     * @param responders ids of the first responders to assign
     * @throws IllegalArgumentException if any id is less than 1
     */
    public void addAssignedResponders(ArrayList<Integer> responders) {
        for (Integer responder : responders) {
            addAssignedResponder(responder);
        }
    }

    /**
     * Removes a first responder from this unit. Does nothing if the responder is not assigned.
     *
     * @param responder id of the first responder to remove
     */
    public void removeAssignedResponder(int responder) {
        assignedResponders.removeIf( i -> i == responder);
    }

    /**
     * Removes every first responder from this unit.
     */
    public void clearAssignedResponders() {
        assignedResponders.clear();
    }
}