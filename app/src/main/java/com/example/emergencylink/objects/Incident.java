package com.example.emergencylink.objects;

import com.example.emergencylink.Exceptions.IncorrectDescription;

public class Incident {

    private int id; //I'd for Incident auto increment from db
    private String title;
    private String description;
    private String location;
    private String status;
    private IncidentType type;

    //Constructors

    //Required Fields Constructor,  generally this should be the mainly required fields
    public Incident(int id, String title, String location, String status, IncidentType type){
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

    public String getStatus() {
        return status;
    }

}