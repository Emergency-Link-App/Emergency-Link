package com.example.emergencylink.objects;
import java.time.Instant;
import java.util.ArrayList;

/**
 * Represents an emergency incident that is reported and dispatched. An incident has descriptive
 * details, a status, a type, a priority, and the ids of the first responders assigned to it.
 * Two incidents are considered equal when they have the same id.
 */
public class Incident {

    /** Id given to an incident that has not been saved yet. */
    public static final int NEW_ID = 0;
    private int id; //Id for Incident auto increment from db
    private String title;
    private String description;
    private String location;
    private IncidentStatus status;
    private IncidentType type;
    private IncidentPriority priority;
    private ArrayList<Integer> assignedResponders;
    private Instant created;
    private Instant updated;

    //Constructors

    //Required Fields Constructor,  generally this should be the mainly required fields
    public Incident(){
        this.id=NEW_ID;
        this.title = "";
        this.description = "";
        this.location = "";
        this.assignedResponders = new ArrayList<>();
    }
    public Incident(int id, String title, String description,String location, IncidentStatus status,
                    IncidentType type, IncidentPriority priority){
        this.id = id;
        this.title = title;
        this.description = description; //can be empty
        this.location = location;
        this.type = type;
        this.status = status;
        this.priority = priority;
        this.assignedResponders = new ArrayList<>();
    }

    public Incident(String title, String description,String location, IncidentStatus status,
                    IncidentType type, IncidentPriority priority){
        this.id = NEW_ID;
        this.title = title;
        this.description = description; //can be empty
        this.location = location;
        this.description = description;
        this.type = type;
        this.status = status;
        this.priority = priority;
        this.assignedResponders = new ArrayList<>();
    }

    public Incident(int id,String title, String description, String location, IncidentStatus status,
                    IncidentType type, IncidentPriority priority, ArrayList<Integer> responders){
        this.id = id;
        this.title = title;
        this.description = description; //can be empty
        this.location = location;
        this.type = type;
        this.status = status;
        this.priority = priority;
        this.assignedResponders = responders == null ? new ArrayList<>() : new ArrayList<>(responders);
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
        this.assignedResponders = new ArrayList<>(other.assignedResponders);
        this.updated = other.getUpdated();
        this.created = other.getCreated();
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
    public ArrayList<Integer> getAssignedResponders() {
        return new ArrayList<>(assignedResponders);
    }
    public Instant getCreated(){
        return this.created;
    }
    public Instant getUpdated(){return this.updated;}




    //=============================================================
    //SETTERS
    //=============================================================

    public void setId(int id){this.id = id;}

    public void setStatus(IncidentStatus status) {
        this.status = status;
    }
    public void setDescription(String description){this.description = description;}
    public void setLocation(String location){this.location = location;}

    /**
     * Assigns a first responder to this incident. A responder that is already assigned is
     * not added a second time.
     *
     * @param responder id of the first responder to assign
     * @throws IllegalArgumentException if the id is less than 1
     */
    public void addAssignedResponder(int responder) {
        if (responder < 1 ) {throw new IllegalArgumentException("First responder id is not valid");}

        if (!assignedResponders.contains(responder)) {assignedResponders.add(responder);}
    }
    public void setType(IncidentType type){
        this.type= type;
    }

    /**
     * Removes a first responder from this incident. Does nothing if the responder is not assigned.
     *
     * @param responder id of the first responder to remove
     */
    public void removeAssignedResponder(int responder) {
        assignedResponders.removeIf( i -> i == responder);
    }
    public void setCreated(Instant dateTime){
        this.created = dateTime;
    }
    public void setUpdated(Instant now) {
        this.updated = now;
    }

    /**
     * Replaces every assigned responder with the given list. The list is copied, so later changes
     * to it do not affect this incident.
     *
     * @param responders ids of the new responders; null is treated as an empty list
     */
    public void replaceAssignedResponders(ArrayList<Integer> responders){
        this.assignedResponders = responders == null ? new ArrayList<>() : new ArrayList<>(responders);
    }

    public void setTitle(String title) { this.title = title;}

    public void setPriority(IncidentPriority priority) { this.priority = priority;}

    /**
     * Compares this incident to another by id only.
     *
     * @param other the object to compare with, expected to be an Incident
     * @return true if both incidents have the same id
     */
    @Override
    public boolean equals(Object other){
        return ((Incident)other).getId() == this.id;
    }

}