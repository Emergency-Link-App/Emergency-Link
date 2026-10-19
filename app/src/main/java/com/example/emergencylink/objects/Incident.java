package com.example.emergencylink.objects;

public class Incident {

    private int id; //I'd for Incident auto increment from db
    private String title;
    private String description;
    private String location;
    private IncidentStatus status;
    private IncidentType type;
    private IncidentPriority priority;

    //Constructors

    //Required Fields Constructor,  generally this should be the mainly required fields
    public Incident(int id, String title, String location, IncidentStatus status, IncidentType type, IncidentPriority priority){
        this.id = id;
        this.title = title;
        this.location = location;
        this.type = type;
        this.status = status;
        this.priority = priority;
    }


    /**
     * Copy constructor for incident class.
     * @param other incident to be copied
     */
    public Incident(Incident other){
        this.id = other.getId();
        this.title = other.getTitle();
        this.description = other.getDescription();
        this.location = other.getLocation();
        this.status = other.getStatus();
        this.type = other.getType();
        this.priority = other.getPriority();
    }

    //=============================================================
    //GETTERS
    //=============================================================
    public  IncidentPriority getPriority(){return priority;}

    public int getId() {
        return id;
    }
    public IncidentType getType(){return this.type;}

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public IncidentStatus getStatus() {
        return status;
    }


    //=============================================================
    //SETTERS
    //=============================================================

    public void setId(int id){this.id = id;}
    public void setStatus(IncidentStatus status) {
        this.status = status;
    }
    public void setPriority(IncidentPriority priority) {
        this.priority = priority;
    }

    public void setInfo(String title, String description, String location) {
        this.title = title;
        this.description = description;
        this.location = location;
    }
}