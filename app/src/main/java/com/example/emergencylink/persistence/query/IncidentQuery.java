package com.example.emergencylink.persistence.query;

import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class IncidentQuery implements Query{

    private final int id;    //Id for Incident auto increment from db
    private final String title;
    private final String description;
    private final String location;
    private final IncidentStatus status;
    private final IncidentType type;
    private final IncidentPriority priority;
    private final ArrayList<Integer> assignedResponders;
    private final Instant created;
    private final Instant updated;
    private final Integer limit;

    private IncidentQuery(Builder builder){
        this.id = builder.incident.getId();
        this.title = builder.incident.getTitle();
        this.description = builder.incident.getDescription();
        this.location = builder.incident.getLocation();
        this.status = builder.incident.getStatus();
        this.type = builder.incident.getType();
        this.priority = builder.incident.getPriority();
        this.assignedResponders = builder.incident.getAssignedResponders();
        this.created = builder.incident.getCreated();
        this.updated = builder.incident.getUpdated();
        this.limit = builder.limit;
    }

    /**
     * factory method - fetch a new IncidentQuery Builder instance
     * @return a new builder instance for new queries
     */
    public static Builder BuilderFactory(){return new Builder();}

    //Getters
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

    public IncidentStatus getStatus() {
        return status;
    }

    public IncidentType getType() {
        return type;
    }

    public IncidentPriority getPriority() {
        return priority;
    }

    public ArrayList<Integer> getAssignedResponders() {
        return assignedResponders;
    }

    public Instant getCreated() {
        return created;
    }

    public Instant getUpdated() {
        return updated;
    }

    public Integer getLimit() {
        return limit;
    }

    /**
     * Class that handles building up the query
     */
    public static final class Builder {

        private final Incident incident = new Incident();
        private Integer limit;

        /**
         * Validates and builds the incident query
         * @return a valid incident query
         * @throws InvalidIncidentException for invalid query
         */
        public IncidentQuery build() throws InvalidIncidentException {
            List<String> errors = validate();

            if (errors != null) throw new InvalidIncidentException(errors);

            return new IncidentQuery(this);
        }

        /**
         * Validates an incident query. returns a list of errors or null
         * @return null if no errors or a list of errors
         */
        private List<String> validate(){

            List<String> errors = new ArrayList<>();

            if(incident.getId() < Incident.NEW_ID) errors.add("Incident ID cannot be negative");
            if(incident.getTitle() != null && incident.getTitle().isEmpty()) errors.add("Title cannot be empty");
            if(incident.getLocation() != null && incident.getLocation().isEmpty()) errors.add("Location cannot be empty");
            if(limit != null && limit <= 0) errors.add("Limit must be greater than 0");

            //TODO Check that no responder has an illegal ID

            //TODO add test for created and updated

            //if there are no errors return null
            return errors.isEmpty() ? null : errors;
        }

        public Builder withId(int id){
            this.incident.setId(id);
            return this;
        }

        public Builder withTitle(String title){
            this.incident.setTitle(title);
            return this;
        }

        public Builder withDescription(String description){
            this.incident.setDescription(description);
            return this;
        }

        public Builder withLocation(String location){
            this.incident.setLocation(location);
            return this;
        }

        public Builder withStatus(IncidentStatus status){
            this.incident.setStatus(status);
            return this;
        }

        public Builder withType(IncidentType type){
            this.incident.setType(type);
            return this;
        }

        public Builder withPriority(IncidentPriority priority){
            this.incident.setPriority(priority);
            return this;
        }

        public Builder withAssignedResponders(ArrayList<Integer> assignedResponders){
            if (assignedResponders != null) {
                this.incident.replaceAssignedResponders(assignedResponders);
            }
            return this;
        }

        public Builder withCreated(Instant created){
            this.incident.setCreated(created);
            return this;
        }

        public Builder withUpdated(Instant updated){
            this.incident.setUpdated(updated);
            return this;
        }

        public Builder withLimit(Integer limit){
            this.limit = limit;
            return this;
        }
    }
}
