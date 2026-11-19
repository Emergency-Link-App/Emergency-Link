package com.example.emergencylink.business.services;


import android.content.pm.InstrumentationInfo;

import com.example.emergencylink.Exceptions.IdAlreadyExists;
import com.example.emergencylink.Exceptions.IncidentDoesNotExistException;
import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.business.validators.IncidentValidator;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentSortOption;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.persistence.interfaces.IncidentRepository;
import com.example.emergencylink.persistence.query.IncidentQuery;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * This class handles the logic of how an incident can be manipulated and validates the state.
 */
public class IncidentService {
    private final IncidentRepository incidentRepo;
    private final IncidentValidator incidentValidator;
    private final Clock clock;
    public IncidentService(IncidentRepository incidentRepo, Clock clock){
        this.incidentRepo = incidentRepo;
        this.incidentValidator = new IncidentValidator();
        this.clock = clock;
    }

    /**
     * Returns an incident based on the provided id.
     * @param id - Unique identifier for incidents
     * @return Incident - the found incident or null
     */
    public Incident getById(int id){
        checkNegID(id);
        return incidentRepo.getById(id);
    }

    /**
     * Returns all the incidents in the current list
     * @return Incident - all the available incidents
     */
    public ArrayList<Incident> getAll(){
        return incidentRepo.getAll();
    }


    /**Add Incident to persistence
     * @param incident incident to add
     * @return added incident if successful
     * @throws IllegalArgumentException with invalid objects
     * @throws InvalidIncidentException when Information about Incident is invalidated
     * @throws IdAlreadyExists when IncidentId already exist in the system
     */
    protected Incident add(Incident incident){
        if(incident == null) {throw new IllegalArgumentException("Incident is required");}
        if(incident.getId()!=0){throw new IllegalArgumentException("Incident already has been assigned an id, use update");}

        incidentValidator.validateOrThrow(incident);

        //set the current created time to now.
        Instant now = Instant.now(clock);
        incident.setCreated(now);
        return incidentRepo.add(incident);
    }

    protected Incident update(Incident incident) {
        if (incident == null) {
            throw new IllegalArgumentException("Incident is required.");
        }

        checkNegID(incident.getId());
        checkIncidentDoesNotExist(incident.getId());

        incidentValidator.validateOrThrow(incident);

        Incident updated = incidentRepo.update(incident);
        Instant now = Instant.now(clock);
        updated.setUpdated(now);
        return updated;
    }
    /**
     * Returns the incidents that match the given filters, ordered by the chosen sort option.
     * @param type     only include this type, or null for any type
     * @param status   only include this status, or null for any status
     * @param priority only include this priority, or null for any priority
     * @param sort     how to order the results; null uses the default (highest priority first)
     * @return a new list of matching incidents, empty if none match
     */
    public ArrayList<Incident> find(IncidentType type, IncidentStatus status,
                                    IncidentPriority priority, IncidentSortOption sort) {
        ArrayList<Incident> results = new ArrayList<>();

        // Keep only incidents that pass every filter that was set.
        for (Incident incident : getAll()) {
            if (type != null && incident.getType() != type) continue;
            if (status != null && incident.getStatus() != status) continue;
            if (priority != null && incident.getPriority() != priority) continue;
            results.add(incident);
        }

        // Fall back to the default sort if none was given.
        results.sort(comparatorFor(sort == null ? IncidentSortOption.PRIORITY_HIGH_FIRST : sort));
        return results;
    }

    /**
     * find incidents based o passed parameters
     * @param id of incident
     * @param title of incidemt
     * @param description of incident
     * @param location of incident
     * @param status of incident
     * @param type of incident
     * @param priority of incident
     * @param assignedResponders of incident
     * @param created of incident
     * @param updated of incident
     * @param limit of incident
     * @return list of incidents matching query params
     * @throws InvalidIncidentException for invalid query params
     */
    public List<Incident> findIncidents(int id
                                        , String title
                                        , String description
                                        , String location
                                        , IncidentStatus status
                                        , IncidentType type
                                        , IncidentPriority priority
                                        , ArrayList<Integer> assignedResponders
                                        , Instant created
                                        , Instant updated
                                        , Integer limit) throws InvalidIncidentException
    {

        //create builder
        IncidentQuery.Builder builder = IncidentQuery.BuilderFactory().withId(id)
                                                                      .withTitle(title)
                                                                      .withDescription(description)
                                                                      .withLocation(location)
                                                                      .withStatus(status)
                                                                      .withType(type)
                                                                      .withPriority(priority)
                                                                      .withAssignedResponders(assignedResponders)
                                                                      .withCreated(created)
                                                                      .withUpdated(updated)
                                                                      .withLimit(limit);

        // validate and build the query THROWS InvalidIncidentException
        IncidentQuery query = builder.build();

        //query persistence
        return incidentRepo.find(query);
    }

    /**
     * Fetch incidents assigned to a first responder (user)
     * @param id user ID to find incidents for
     * @param limit max number of entries to return
     * @return list containing incidents assigned to a first responder (user)
     * @throws IllegalArgumentException for invalid user ID
     */
    public List<Incident> findIncidentsByUserId(int id, Integer limit) throws IllegalArgumentException {

        //validate inputs
        if(id <= Incident.NEW_ID) throw new IllegalArgumentException("user ID must be greater than 0");
        if(limit != null && limit <= 0) throw new IllegalArgumentException("Limit must be greater than 0 OR nil");

        //query persistence
        return incidentRepo.findByUserID(id, limit);
    }

    //===============================================
    //HELPERS
    //===============================================
    private void checkIncidentDoesNotExist(int id){
        if(incidentRepo.getById(id)==null){throw new IncidentDoesNotExistException(id);}
    }

    private void checkNegID(int id){
        if(id<1){throw new InvalidIdException();}
    }

    // Returns the comparator that orders incidents for the chosen sort option.
    private Comparator<Incident> comparatorFor(IncidentSortOption sort) {
        switch (sort) {
            // Enum order is LOW < MEDIUM < HIGH < CRITICAL, so this puts LOW first.
            case PRIORITY_LOW_FIRST:
                return (a, b) -> a.getPriority().compareTo(b.getPriority());

            // Ids are auto-incremented, so a higher id means a newer incident.
            case NEWEST_FIRST:
                return (a, b) -> Integer.compare(b.getId(), a.getId());
            case OLDEST_FIRST:
                return (a, b) -> Integer.compare(a.getId(), b.getId());

            // The chosen status goes first, then priority/newest within each group.
            case STATUS_NEW_FIRST:
                return statusFirst(IncidentStatus.NEW);
            case STATUS_IN_PROGRESS_FIRST:
                return statusFirst(IncidentStatus.IN_PROGRESS);
            case STATUS_RESOLVED_FIRST:
                return statusFirst(IncidentStatus.RESOLVED);

            case TITLE:
                return (a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle());

            // Default sort for dispatchers: most urgent incidents at the top.
            case PRIORITY_HIGH_FIRST:
            default:
                // Highest priority first, then newest first as a tiebreaker.
                return (a, b) -> {
                    int cmp = b.getPriority().compareTo(a.getPriority());
                    return cmp != 0 ? cmp : Integer.compare(b.getId(), a.getId());
                };
        }
    }

    // Puts incidents with the chosen status first, then orders each group by
    // highest priority, then newest. The remaining statuses keep their enum order.
    private Comparator<Incident> statusFirst(IncidentStatus first) {
        return (a, b) -> {
            int rankA = a.getStatus() == first ? -1 : a.getStatus().ordinal();
            int rankB = b.getStatus() == first ? -1 : b.getStatus().ordinal();
            int cmp = Integer.compare(rankA, rankB);
            if (cmp != 0) return cmp;

            cmp = b.getPriority().compareTo(a.getPriority());
            return cmp != 0 ? cmp : Integer.compare(b.getId(), a.getId());
        };
    }
}
