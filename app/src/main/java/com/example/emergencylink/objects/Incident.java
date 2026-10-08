package com.example.emergencylink.objects;

import com.example.emergencylink.Exceptions.IncorrectDescription;

public class Incident {

    private int id; //I'd for Incident auto increment from db
    private String title;
    private String description;
    private String location;
    private String status;

    //Constructor
    public Incident(int id, String title, String description, String location, String status) throws IncorrectDescription {
        this.id = id;
        this.title = title;
        this.description = description;
        if(description == null || description.isEmpty()){
            throw new IncorrectDescription();
        }
        this.location = location;
        this.status = status;
    }

    //getters
    public int getId() {
        return id;
    }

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