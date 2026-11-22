package com.example.emergencylink.persistence.query;

import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentSortOption;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Immutable description of an incident search.
 * Null fields, an ID of 0, or an empty responder list mean that the field is not used as a filter.
 */
public class IncidentQuery implements Query {

    private final int id;
    private final String title;
    private final String description;
    private final String location;
    private final IncidentStatus status;
    private final IncidentType type;
    private final IncidentPriority priority;
    private final ArrayList<Integer> assignedResponders;   // never null, empty = no filter
    private final Instant created;
    private final Instant updated;
    private final Integer limit;
    private final IncidentSortOption sort;

    /**
     * Creates an incident query using the values provided by the builder.
     *
     * @param b the builder containing the query criteria
     */
    private IncidentQuery(Builder b) {
        this.id = b.id;
        this.title = b.title;
        this.description = b.description;
        this.location = b.location;
        this.status = b.status;
        this.type = b.type;
        this.priority = b.priority;
        this.assignedResponders = new ArrayList<>(b.assignedResponders);
        this.created = b.created;
        this.updated = b.updated;
        this.limit = b.limit;
        this.sort = b.sort == null ? IncidentSortOption.PRIORITY_HIGH_FIRST : b.sort;
    }

    /**
     * Creates a new builder for configuring an incident query.
     *
     * @return a new query builder
     */
    public static Builder BuilderFactory() { return new Builder(); }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public IncidentStatus getStatus() { return status; }
    public IncidentType getType() { return type; }
    public IncidentPriority getPriority() { return priority; }

    /**
     * Returns a copy of the assigned responder IDs.
     *
     * @return a new list containing the responder IDs
     */
    public ArrayList<Integer> getAssignedResponders() { return new ArrayList<>(assignedResponders); }

    public Instant getCreated() { return created; }
    public Instant getUpdated() { return updated; }
    public Integer getLimit() { return limit; }

    /**
     * Builder used to configure and validate an incident query before creating it.
     */
    public static final class Builder {

        private int id = Incident.NEW_ID;   // 0 = any id
        private String title;
        private String description;
        private String location;
        private IncidentStatus status;
        private IncidentType type;
        private IncidentPriority priority;
        private final ArrayList<Integer> assignedResponders = new ArrayList<>();
        private Instant created;
        private Instant updated;
        private Integer limit;
        private IncidentSortOption sort;

        /**
         * Validates the query criteria and creates an IncidentQuery.
         *
         * @return the constructed incident query
         * @throws InvalidIncidentException if the query contains invalid values
         */
        public IncidentQuery build() throws InvalidIncidentException {
            List<String> errors = validate();
            if (!errors.isEmpty()) throw new InvalidIncidentException(errors);
            return new IncidentQuery(this);
        }

        /**
         * Checks the query criteria for invalid values.
         *
         * @return a list of validation error messages; empty if the criteria are valid
         */
        private List<String> validate() {
            List<String> errors = new ArrayList<>();

            if (id < Incident.NEW_ID) errors.add("Incident ID cannot be negative");
            if (title != null && title.isEmpty()) errors.add("Title cannot be empty");
            if (location != null && location.isEmpty()) errors.add("Location cannot be empty");
            if (limit != null && limit <= 0) errors.add("Limit must be greater than 0");
            for (int responderId : assignedResponders) {
                if (responderId < 1) {
                    errors.add("Responder ID must be greater than 0");
                    break;
                }
            }
            return errors;
        }

        public Builder withSort(IncidentSortOption sort) { this.sort = sort; return this; }
        public Builder withId(int id) { this.id = id; return this; }
        public Builder withTitle(String title) { this.title = title; return this; }
        public Builder withDescription(String description) { this.description = description; return this; }
        public Builder withLocation(String location) { this.location = location; return this; }
        public Builder withStatus(IncidentStatus status) { this.status = status; return this; }
        public Builder withType(IncidentType type) { this.type = type; return this; }
        public Builder withPriority(IncidentPriority priority) { this.priority = priority; return this; }

        /**
         * Sets the responder IDs used to filter incidents.
         *
         * @param responders the responder IDs to include in the query
         * @return this builder
         */
        public Builder withAssignedResponders(List<Integer> responders) {
            this.assignedResponders.clear();
            if (responders != null) this.assignedResponders.addAll(responders);
            return this;
        }

        public Builder withCreated(Instant created) { this.created = created; return this; }
        public Builder withUpdated(Instant updated) { this.updated = updated; return this; }
        public Builder withLimit(Integer limit) { this.limit = limit; return this; }

    }

    public IncidentSortOption getSort() { return sort; }
}