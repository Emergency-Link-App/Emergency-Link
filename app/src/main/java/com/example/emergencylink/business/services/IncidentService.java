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
        incident.setUpdated(now);
        return incidentRepo.add(incident);
    }

    protected Incident update(Incident incident) {
        if (incident == null) {
            throw new IllegalArgumentException("Incident is required.");
        }

        checkNegID(incident.getId());
        checkIncidentDoesNotExist(incident.getId());

        incidentValidator.validateOrThrow(incident);

        // The created time is owned by the stored record; callers (e.g. the edit form) don't carry it.
        incident.setCreated(incidentRepo.getById(incident.getId()).getCreated());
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
     */
    public ArrayList<Incident> find(IncidentType type, IncidentStatus status,
                                    IncidentPriority priority, IncidentSortOption sort) {
        return new ArrayList<>(findIncidents(Incident.NEW_ID, null, null, null,
                status, type, priority, null, null, null, null, sort));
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
    public List<Incident> findIncidents(int id, String title, String description, String location,
                                        IncidentStatus status, IncidentType type, IncidentPriority priority,
                                        ArrayList<Integer> assignedResponders, Instant created,
                                        Instant updated, Integer limit, IncidentSortOption sort) {
        IncidentQuery query = IncidentQuery.BuilderFactory()
                .withId(id).withTitle(title).withDescription(description).withLocation(location)
                .withStatus(status).withType(type).withPriority(priority)
                .withAssignedResponders(assignedResponders)
                .withCreated(created).withUpdated(updated)
                .withLimit(limit).withSort(sort)
                .build();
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
    private void checkIncidentDoesNotExist(int id){
        if(incidentRepo.getById(id)==null){throw new IncidentDoesNotExistException(id);}
    }

    private void checkNegID(int id){
        if(id<1){throw new InvalidIdException();}
    }

}
