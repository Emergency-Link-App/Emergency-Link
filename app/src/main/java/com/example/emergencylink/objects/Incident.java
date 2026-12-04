package com.example.emergencylink.objects;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents an emergency incident that is reported and dispatched. An incident has descriptive
 * details, a status, a type, a priority, and one or more unit (the response team sent to it).
 * Two incidents are considered equal when they have the same id.
 */
public class Incident {

    /** Id given to an incident that has not been saved yet. */
    public static final int NEW_ID = 0;

    /** Value of the assigned unit id for an incident that has no unit assigned. */
    public static final int NO_UNIT = 0;

    private int id; //Id for Incident auto increment from db
    private String title;
    private String description;
    private String location;
    private IncidentStatus status;
    private IncidentType type;
    private IncidentPriority priority;
    private final ArrayList<Integer> assignedUnits = new ArrayList<>(); // ids of the units sent to this incident
    private Instant created;
    private Instant updated;

    public Incident(){
        this.id=NEW_ID;
        this.title = "";
        this.description = "";
        this.location = "";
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
    }

    public Incident(String title, String description,String location, IncidentStatus status,
                    IncidentType type, IncidentPriority priority){
        this(NEW_ID, title, description, location, status, type, priority);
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
        this.assignedUnits.addAll(other.getAssignedUnits());
        this.updated = other.getUpdated();
        this.created = other.getCreated();
    }

    //=============================================================
    //GETTERS
    //=============================================================
    public IncidentPriority getPriority(){return priority;}
    public int getId() {return id;}
    public IncidentType getType(){return this.type;}
    public String getTitle() {return title;}
    public String getDescription() {return description;}
    public String getLocation() {return location;}
    public IncidentStatus getStatus() {return status;}
    public Instant getCreated(){return this.created;}
    public Instant getUpdated(){return this.updated;}
    public ArrayList<Integer> getAssignedUnits() {return new ArrayList<>(assignedUnits);}
    //=============================================================
    //SETTERS
    //=============================================================
    public void setId(int id){this.id = id;}
    public void setStatus(IncidentStatus status) {this.status = status;}
    public void setDescription(String description){this.description = description;}
    public void setLocation(String location){this.location = location;}
    public void setType(IncidentType type){this.type= type;}
    public void setCreated(Instant dateTime){this.created = dateTime;}
    public void setUpdated(Instant now) {this.updated = now;}
    public void setTitle(String title) { this.title = title;}
    public void setPriority(IncidentPriority priority) { this.priority = priority;}

    /**
     * Assigns a unit to this incident. A unit that is already assigned is not added a second time.
     * @param unitId id of the unit to assign
     * @throws IllegalArgumentException if the id is less than 1
     */
    public void addAssignedUnit(int unitId) {
        if (unitId < 1) throw new IllegalArgumentException("Unit id is not valid");
        if (!assignedUnits.contains(unitId)) assignedUnits.add(unitId);
    }

    /**
     * Removes a unit from this incident. Does nothing if the unit is not assigned.
     * @param unitId id of the unit to remove
     */
    public void removeAssignedUnit(int unitId) {
        assignedUnits.removeIf(i -> i == unitId);
    }

    /**
     * Replaces every assigned unit with the given list. The list is copied.
     * @param units ids of the new units; null is treated as an empty list
     */
    public void replaceAssignedUnits(List<Integer> units) {
        assignedUnits.clear();
        if (units != null) assignedUnits.addAll(units);
    }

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