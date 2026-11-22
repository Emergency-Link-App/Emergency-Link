package com.example.emergencylink.business.services;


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

import java.util.List;

/**
 * This class handles the logic of how an incident can be manipulated and validates the state.
 * It sits between the repository and {@link DispatchService}: it checks ids and data, sets the
 * created and updated times, and runs searches. Responder statuses and history are not its job.
 */
public class IncidentService {
    private final IncidentRepository incidentRepo;
    private final IncidentValidator incidentValidator;
    private final Clock clock;

    /**
     * Creates the service.
     * @param incidentRepo where incidents are stored
     * @param clock the source of "now" for created, updated and deleted times (a fixed clock can be used in tests)
     */
    public IncidentService(IncidentRepository incidentRepo, Clock clock){
        this.incidentRepo = incidentRepo;
        this.incidentValidator = new IncidentValidator();
        this.clock = clock;
    }

    /**
     * Returns an incident based on the provided id.
     * @param id - Unique identifier for incidents
     * @return Incident - the found incident or null
     * @throws InvalidIdException if the id is less than 1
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


    /**
     * Adds a new incident to persistence.
     * <p>
     * The incident is validated, then its created and updated times are both set to now before
     * it is saved. Note that this changes the incident object that was passed in. The id is
     * assigned by the repository.
     *
     * @param incident incident to add; must not have an id yet
     * @return the added incident, or null if the repository could not save it
     * @throws IllegalArgumentException if the incident is null or already has an id (use update)
     * @throws InvalidIncidentException when Information about Incident is invalidated
     */
    protected Incident add(Incident incident){
        if(incident == null) {throw new IllegalArgumentException("Incident is required");}
        if(incident.getId()!=Incident.NEW_ID){throw new IllegalArgumentException("Incident already has been assigned an id, use update");}

        incidentValidator.validateOrThrow(incident);

        //set the current created time to now.
        Instant now = Instant.now(clock);
        incident.setCreated(now);
        incident.setUpdated(now);
        return incidentRepo.add(incident);
    }
    /**
     * Saves changes to an existing incident.
     * <p>
     * The incident must already exist and pass validation. The created time is taken from
     * the stored record (the edit form doesn't carry it) and the updated time is set to now.
     * Note that this changes the incident object that was passed in.
     *
     * @param incident the edited incident; its id must match a stored incident
     * @return the saved incident, or null if the repository could not save it
     * @throws IllegalArgumentException if incident is null
     * @throws InvalidIdException if the id is less than 1
     * @throws IncidentDoesNotExistException if no incident has that id
     * @throws InvalidIncidentException if the incident's data is invalid
     */
    protected Incident update(Incident incident) {
        if (incident == null) {
            throw new IllegalArgumentException("Incident is required.");
        }

        checkNegID(incident.getId());
        Incident existing = incidentRepo.getById(incident.getId());
        if (existing == null) throw new IncidentDoesNotExistException(incident.getId());

        incidentValidator.validateOrThrow(incident);

        // The created time is owned by the stored record; callers (e.g. the edit form) don't carry it.
        incident.setCreated(existing.getCreated());
        Instant old = incident.getUpdated();
        incident.setUpdated(Instant.now(clock));
        Incident updated = incidentRepo.update(incident);

        //If the incident fails to updated reset the updated time.
        if(updated ==null){
            incident.setUpdated(old);
        }
        return updated;
    }
    /**
     * Returns the incidents that match the given filters, ordered by the chosen sort option.
     * @param type     only include this type, or null for any type
     * @param status   only include this status, or null for any status
     * @param priority only include this priority, or null for any priority
     * @param sort     how to order the results; null uses the default (highest priority first)
     * @return a new list of matching incidents, empty if none match
     * @throws InvalidIncidentException if the query is invalid
     */
    public ArrayList<Incident> find(IncidentType type, IncidentStatus status,
                                    IncidentPriority priority, IncidentSortOption sort) {
        IncidentQuery query = IncidentQuery.BuilderFactory()
                .withId(Incident.NEW_ID)
                .withStatus(status).withType(type).withPriority(priority)
                .withSort(sort)
                .build();
        return new ArrayList<>(findIncidents(query));
    }

    /**
     * Finds incidents matching a prepared query.
     * @param query the search criteria; build it with IncidentQuery.BuilderFactory()
     * @return list of incidents matching the query, empty if none match
     * @throws IllegalArgumentException if query is null
     * @throws InvalidIncidentException if the query is invalid
     */
    public List<Incident> findIncidents(IncidentQuery query) {
        if (query == null) throw new IllegalArgumentException("Query is required");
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

    /**
     * Deletes an incident that has not been resolved.
     * @throws InvalidIdException if the id is invalid
     * @throws IncidentDoesNotExistException if no such incident exists
     * @throws IllegalStateException if the incident is resolved
     */
    protected Instant delete(int id) {
        checkNegID(id);
        Incident existing = incidentRepo.getById(id);
        if (existing == null) throw new IncidentDoesNotExistException(id);

        if (existing.getStatus() == IncidentStatus.RESOLVED) {
            throw new IllegalStateException("Resolved incidents cannot be deleted");
        }

        //return the time that the incident was deleted if successfull;
        if(incidentRepo.delete(id)){
            return Instant.now(clock);
        }
        return null;
    }

    //===============================================
    //HELPERS
    //===============================================
    /**
     * Rejects ids that cannot belong to a stored incident. Ids start at 1, so zero and
     * negative values are both invalid.
     * @param id the id to check
     * @throws InvalidIdException if the id is less than 1
     */

    private void checkNegID(int id){
        if(id<= Incident.NEW_ID){throw new InvalidIdException();}
    }

}
