package com.example.emergencylink.business.services;
import com.example.emergencylink.Exceptions.IdAlreadyExists;
import com.example.emergencylink.Exceptions.IncidentDoesNotExistException;
import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.business.validators.IncidentValidator;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.data.interfaces.IncidentRepository;
import com.example.emergencylink.objects.IncidentMemento;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

public class IncidentService implements Service<Incident>{
    private final IncidentRepository incidentRepo;
    private final IncidentValidator incidentValidator;
    private final Map<Integer, Stack<IncidentMemento>> history = new HashMap<>();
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

    public Incident add(Incident incident){
        if(incident == null) {throw new IllegalArgumentException("Incident is required");}
        if(incident.getId()!=0){throw new IllegalArgumentException("Incident already has been assigned an id, use update");}

        List<String> errors = incidentValidator.validate(incident);
        if(!errors.isEmpty()) {
            throw new InvalidIncidentException(errors);
        }
        return incidentRepo.add(incident);
    }

    /**
     * Deletes an existing incident with the id given.
     * @param id - Unique identifier for incidents
     */
    public void delete(int id){
        checkNegID(id);
        checkIncidentDoesNotExist(id);
        incidentRepo.deleteById(id);

        //Knock the view to prompt deleted. Or show the list of incidents.
    }

    /**
     * Validates the updated incident for updating the current incident
     * @param incident the updated incident
     * @return incident the correct updated one
     */

    public Incident update(Incident incident) {
        if (incident == null) {
            throw new IllegalArgumentException("Incident is required.");
        }

        checkNegID(incident.getId());
        checkIncidentDoesNotExist(incident.getId());

        List<String> errors = incidentValidator.validate(incident);
        if (!errors.isEmpty()) {
            throw new InvalidIncidentException(errors);
        }

        saveCurrentSnapshot(incident.getId());

        return incidentRepo.update(incident);
    }

    public Incident undoUpdate(int id) {
        checkNegID(id);
        checkIncidentDoesNotExist(id);

        Stack<IncidentMemento> incidentHistory = history.get(id);

        if (incidentHistory == null || incidentHistory.isEmpty()) {
            throw new IllegalStateException(
                    "No previous update to undo for incident " + id
            );
        }

        IncidentMemento memento = incidentHistory.pop();
        Incident restoredIncident = memento.restore();

        return incidentRepo.update(restoredIncident);
    }

    //===============================================
    //HELPERS
    //===============================================

    //To avoid dry
    private void checkIncidentDoesNotExist(int id){
        if(incidentRepo.getById(id)==null){throw new IncidentDoesNotExistException(id);}
    }

    //To avoid dry
    private void checkNegID(int id){
        if(id<1){throw new InvalidIdException();}
    }

    /**
     * Saves the current incident snapshot for restore
     * @param currentId the id for the incident that needs to be updated
     */
    private void saveCurrentSnapshot(int currentId){
        // Save the current state before updating
        Incident existingIncident = incidentRepo.getById(currentId);
        history.computeIfAbsent(currentId, id -> new Stack<>())
                .push(new IncidentMemento(existingIncident));
    }
}
