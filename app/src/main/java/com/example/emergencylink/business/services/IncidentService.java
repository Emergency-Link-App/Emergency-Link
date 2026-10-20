package com.example.emergencylink.business.services;
import com.example.emergencylink.Exceptions.FirstResponderUnavailableException;
import com.example.emergencylink.Exceptions.IdAlreadyExists;
import com.example.emergencylink.Exceptions.IncidentDoesNotExistException;
import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.Exceptions.UserTypeMismatchException;
import com.example.emergencylink.business.validators.IncidentValidator;
import com.example.emergencylink.objects.FirstResponder;
import com.example.emergencylink.objects.FirstResponderStatus;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.data.interfaces.IncidentRepository;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.User;

import java.util.ArrayList;
import java.util.List;
public class IncidentService implements Service<Incident>{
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
        checkNegIncidentID(id);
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
        if(incident.getId()!=0){throw new IdAlreadyExists("Incident already has ID, use update");}

        List<String> errors = incidentValidator.validate(incident);
        if(!errors.isEmpty()) {
            throw new InvalidIncidentException(errors);
        }
        return incidentRepo.add(incident);
    }

    /**
     * Updates the Incident, if exists, by the new given status
     * @param id for the current incident
     * @param status the new status
     */
    public Incident updateStatus(int id, IncidentStatus status){
        //input check //fixed
        if(status == null){throw new IllegalArgumentException("Incident Status is required.");}
        checkNegIncidentID(id);
        checkIncidentExists(id);

        Incident existingIncident = incidentRepo.getById(id);
        existingIncident.setStatus(status); //send to persistence to save

        return existingIncident;
    }

    /**
     * Updates the Incident, if exists, by the new given priority
     * @param id for the current incident
     * @param priority the new priority
     */
    public Incident updatePriority(int id, IncidentPriority priority){
        //input check
        if(priority == null){throw new IllegalArgumentException("Incident Priority level is required.");}
        checkNegIncidentID(id);
        checkIncidentExists(id);

        Incident existingIncident = incidentRepo.getById(id);
        existingIncident.setPriority(priority);

        return existingIncident; //send to persistence to save

        //Knock the view to prompt updated or show the update.
    }


    /**
     * Deletes an existing incident with the id given.
     * @param id - Unique identifier for incidents
     */
    public void delete(int id){
        checkNegIncidentID(id);
        checkIncidentExists(id);
        incidentRepo.deleteById(id);

        //Knock the view to prompt deleted. Or show the list of incidents.
    }

    public Incident updateInfo(int id, String title, String description, String location) {
        checkNegIncidentID(id);
        checkIncidentExists(id);
        if(title == null){throw new IllegalArgumentException("Title for an incident is required.");}
        if(location == null){throw new IllegalArgumentException("Location for the incident is required.");}
        if(description==null){throw new IllegalArgumentException("Description for the incident has to be empty or filled.");}


        //finding incident
        Incident existingIncident = incidentRepo.getById(id);

        //validating incident
        List<String> errors = incidentValidator.validate(new Incident(0, title,description,location, IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW));
        if(!errors.isEmpty()) {
            throw new InvalidIncidentException(errors);
        }

        // After validation:
        existingIncident.setInfo(title, description, location);
        //Send back to persistence to save
        return existingIncident;
    }

    /**
     * Updates and validates the Incident, if exists
     * @param newIncident for the new incident
     * @return Incident - the updated incident
     */
    public Incident updateIncident(Incident newIncident){

        if(newIncident == null){throw new IllegalArgumentException("Incident is required");}

        incidentValidator.validate(newIncident);

        //check if Incident exists
        checkIncidentExists(newIncident.getId());


        return incidentRepo.updateIncident(newIncident);
    }
    /**
     * Assigns a First Responder to an incident
     * @param incidentId - for the current incident
     * @param user - the first responder that is going to be assigned this
     * @return Incident - the updated incident
     */
    public Incident assignFirstResponder(int incidentId, User user) {
        checkNegIncidentID(incidentId);
        checkIncidentExists(incidentId);
        checkReqUser(user);
        user.validateUser();
        validateUserTypeFirstResponder(user);

        FirstResponder firstResponder = (FirstResponder) user;
        Incident existingIncident = incidentRepo.getById(incidentId);

        //Check to make sure first responder is available
        validateFirstResponderAvailability(firstResponder);

        //Assigning first responder to incident and changing status
        existingIncident.addAssignedResponder(firstResponder.getId());
        existingIncident.setStatus(IncidentStatus.IN_PROGRESS);

        incidentRepo.updateIncident(existingIncident);

        //send back to presentation
        return existingIncident;
    }

    //===============================================
    //HELPERS
    //===============================================

    //To avoid dry
    private void checkIncidentExists(int id){
        if(getById(id)==null){throw new IncidentDoesNotExistException(id);}
    }

    //To avoid dry
    private void checkNegIncidentID(int id){
        if(id<1){throw new InvalidIdException();}
    }

    private void validateUserTypeFirstResponder(User user){
        if (!(user instanceof FirstResponder)) {throw new UserTypeMismatchException();}
    }

    private void validateFirstResponderAvailability(FirstResponder firstResponder){
        if(firstResponder.getStatus() != FirstResponderStatus.Available){
            throw new FirstResponderUnavailableException("The requested first responder is unavailable or already responding");
        }
    }

    private void checkReqUser(User user){
        if(user == null){
            throw new IllegalArgumentException("The user is required");
        }
    }
}
