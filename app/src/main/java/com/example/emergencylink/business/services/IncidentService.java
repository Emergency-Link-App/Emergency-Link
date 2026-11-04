package com.example.emergencylink.business.services;


import com.example.emergencylink.Exceptions.IdAlreadyExists;
import com.example.emergencylink.Exceptions.IncidentDoesNotExistException;
import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.business.validators.IncidentValidator;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.persistence.interfaces.IncidentRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * This class handles the logic of how an incident can be manipulated and validates the state.
 */
public class IncidentService implements Service{
    private final IncidentRepository incidentRepo;
    private final IncidentValidator incidentValidator;
    public IncidentService(IncidentRepository incidentRepo){
        this.incidentRepo = incidentRepo;
        this.incidentValidator = new IncidentValidator();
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

        List<String> errors = incidentValidator.validate(incident);
        if(!errors.isEmpty()) {
            throw new InvalidIncidentException(errors);
        }
        return incidentRepo.add(incident);
    }

    protected void update(Incident incident) {
        if (incident == null) {
            throw new IllegalArgumentException("Incident is required.");
        }

        checkNegID(incident.getId());
        checkIncidentDoesNotExist(incident.getId());

        List<String> errors = incidentValidator.validate(incident);
        if (!errors.isEmpty()) {
            throw new InvalidIncidentException(errors);
        }

        incidentRepo.update(incident);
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
