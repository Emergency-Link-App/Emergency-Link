package com.example.emergencylink.objects;

import java.util.ArrayList;

public class Unit {
    public static final int NEW_ID = 0;
    private int id; //Id for Unit auto increment from db
    private String unitName;
    private IncidentType unitType;
    private String assignedLocation;
    private ArrayList<Integer> assignedResponders;

    //Constructors
    public Unit(){
        this.id=0;
        this.unitName = "";
        this.unitType = null;
        this.assignedLocation = "";
        this.assignedResponders = new ArrayList<>();
    }
    public Unit(int id, String unitName, IncidentType unitType, String assignedLocation){
        this.id = id;
        this.unitName = unitName;
        this.unitType = unitType;
        this.assignedLocation = assignedLocation;
        this.assignedResponders = new ArrayList<>();
    }

    /**
     * Copy constructor for incident class.
     * @param other incident to be copied
     */
    public Unit(Unit other){
        this.id = other.getId();
        this.unitName = other.getUnitName();
        this.unitType = other.getUnitType();
        this.assignedLocation = other.getAssignedLocation();
        this.assignedResponders = new ArrayList<>(other.getAssignedResponders());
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

    //=============================================================
    //SETTERS
    //=============================================================
    public void setId(int id){this.id = id;}
    public void setUnitName(String unitName){this.unitName = unitName;}
    public void setUnitType(IncidentType unitType){this.unitType = unitType;}
    public void setAssignedLocation(String assignedLocation){this.assignedLocation = assignedLocation;}
    public void addAssignedResponder(int responder) {
        if (responder < 1 ) {throw new IllegalArgumentException("First responder id is not valid");}

        if (!assignedResponders.contains(responder)) {assignedResponders.add(responder);}
    }

    public void addAssignedResponders(ArrayList<Integer> responders) {
        for (Integer responder : responders) {
            addAssignedResponder(responder);
        }
    }

    public void removeAssignedResponder(int responder) {
        assignedResponders.removeIf( i -> i == responder);
    }

    public void clearAssignedResponders() {
        assignedResponders.clear();
    }
}
