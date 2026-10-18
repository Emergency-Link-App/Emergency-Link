package com.example.emergencylink.objects;

public class Incident {

    private int id; //I'd for Incident auto increment from db
    private String title;
    private String description;
    private String location;
    private IncidentStatus status;
    private IncidentType type;

    //Constructors

    //Required Fields Constructor,  generally this should be the mainly required fields
    public Incident(int id, String title, String location, IncidentStatus status, IncidentType type){
        this.id = id;
        this.title = title;
        this.location = location;
        this.type = type;
        this.status = status;
    }


    /**
     * Copy constructor for incident class.
     * @param other
     */
    public Incident(Incident other){
        this.id = other.getId();
        this.title = other.getTitle();
        this.description = other.getDescription();
        this.location = other.getLocation();
        this.status = other.getStatus();
        this.type = other.getType();
    }

    //getters
    public int getId() {
        return id;
    }
    public IncidentType getType(){return this.type;}
    public void setId(int id){this.id = id;}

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

    //Status Updater for implementing IncidentUpdate
    public void setStatus(IncidentStatus status) {
        this.status = status;
    }
}