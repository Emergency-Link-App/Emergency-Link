package com.example.emergencylink.business.services;

import com.example.emergencylink.Exceptions.FirstResponderUnavailableException;
import com.example.emergencylink.Exceptions.IdAlreadyExists;
import com.example.emergencylink.Exceptions.IncidentDoesNotExistException;
import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.Exceptions.UserTypeMismatchException;
import com.example.emergencylink.business.validators.IncidentValidator;
import com.example.emergencylink.objects.FirstResponder;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.persistence.interfaces.IncidentRepository;
import com.example.emergencylink.objects.IncidentMemento;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.User;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

public class IncidentService{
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

    /**
     * Assigns a First Responder to an incident
     * @param incidentId - for the current incident
     * @param user - the first responder that is going to be assigned this
     * @return Incident - the updated incident
     */
    public Incident assignFirstResponder(int incidentId, User user) {
        checkNegID(incidentId);
        checkIncidentDoesNotExist(incidentId);
        if(user == null){throw new IllegalArgumentException("The user is required");}

        user.validateUser();
        validateUserTypeFirstResponder(user);

        FirstResponder firstResponder = (FirstResponder) user;
        Incident existingIncident = incidentRepo.getById(incidentId);

        //Check to make sure first responder is available
        validateFirstResponderAvailability(firstResponder);

        //Assigning first responder to incident and changing status
        existingIncident.addAssignedResponder(firstResponder.getId());
        existingIncident.setStatus(IncidentStatus.IN_PROGRESS);

        incidentRepo.update(existingIncident);

        //send back to presentation
        return existingIncident;
    }
    public Incident updateAssignedResponder(int incidentId, User user) {
        checkNegID(incidentId);
        checkIncidentDoesNotExist(incidentId);

        Incident incident = incidentRepo.getById(incidentId);
        List<Integer> currentResponderIds =
                incident.getAssignedResponders();

        // Validate the new responder before removing the existing assignment.
        if (user != null) {
            if (!(user instanceof FirstResponder)) {
                throw new UserTypeMismatchException();
            }

            user.validateUser();

            FirstResponder newResponder = (FirstResponder) user;

            // If the selected responder is already the only assignment,
            // there is nothing to change.
            if (currentResponderIds.size() == 1
                    && currentResponderIds.contains(newResponder.getId())) {
                return incident;
            }

            validateFirstResponderAvailability(newResponder);
        }

        // Remove all previous responder assignments.
        for (Integer responderId : currentResponderIds) {
            incident.removeAssignedResponder(responderId);
        }

        // Assign the new responder, unless "Select..." was chosen.
        if (user != null) {
            FirstResponder newResponder = (FirstResponder) user;
            incident.addAssignedResponder(newResponder.getId());
            incident.setStatus(IncidentStatus.IN_PROGRESS);
        }

        return incidentRepo.update(incident);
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

    /**
     * Saves the current incident snapshot for restore
     * @param currentId the id for the incident that needs to be updated
     */
    private void saveCurrentSnapshot(int currentId) {
        // Save the current state before updating
        Incident existingIncident = incidentRepo.getById(currentId);
        history.computeIfAbsent(currentId, id -> new Stack<>())
                .push(new IncidentMemento(existingIncident));
    }
    private void validateUserTypeFirstResponder(User user){
        if (!(user instanceof FirstResponder)) {throw new UserTypeMismatchException();}
    }

    private void validateFirstResponderAvailability(FirstResponder firstResponder){
        if(firstResponder.getStatus() != CallStatus.Available){
            throw new FirstResponderUnavailableException("The requested first responder is unavailable or already responding");
        }
    }


}
