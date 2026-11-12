package com.example.emergencylink.business.services;
import com.example.emergencylink.Exceptions.FirstResponderUnavailableException;
import com.example.emergencylink.Exceptions.IncidentDoesNotExistException;
import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.Exceptions.UserTypeMismatchException;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;


import java.util.ArrayList;
import java.util.List;

/**
 * This class is responsible for handling the logic for how a user and the application can
 * work with incidents in the process of managing incidents. For logic and application flow not for
 * direct validation of the objects/users.
 * Ex: Create Incident checks if the user is allowed to create a request and if a new request can be resolved or not.
 *
 */
public class DispatchService {
    private final IncidentService incidentService;
    private final UserService userService;

    //constructor.
    public DispatchService(IncidentService incidentService, UserService userService){
        this.userService = userService;
        this.incidentService = incidentService;
    }

    /**
     *
     * @param incident
     * @return
     */
    public Incident createIncident(Incident incident){
        if(incident==null){
            throw new IllegalArgumentException("Incident must not be null");
        }
        if(incident.getStatus()==null){
            throw new InvalidIncidentException(List.of("Status must not be null"));}
        if(incident.getStatus().equals(IncidentStatus.RESOLVED)){
            throw new InvalidIncidentException(List.of("New Incidents cannot be created as resolved"));
        }
        checkRespondersAvailable(incident.getAssignedResponders());

        if(incident.getAssignedResponders()!=null){
            assignResponders(incident);
        }

        return incidentService.add(incident);
    }

    /*
    * This controls logic flow for Updating incidents and updates users and the incident as necessary.
     */
    public void updateIncident(Incident updatedIncident) {
        if (updatedIncident == null) {
            throw new IllegalArgumentException("Incident Must not be null");
        }

        Incident oldIncident = incidentService.getById(updatedIncident.getId());
        if (oldIncident == null) {
            throw new IncidentDoesNotExistException(updatedIncident.getId());
        }

        boolean wasResolved = oldIncident.getStatus() == IncidentStatus.RESOLVED;
        boolean isResolved = updatedIncident.getStatus() == IncidentStatus.RESOLVED;

        List<Integer> removedIDs = new ArrayList<>();
        List<Integer> addedIDs = new ArrayList<>();
        if (usersChanged(addedIDs, removedIDs, updatedIncident, oldIncident)) {
            updateFirstResponders(removedIDs, addedIDs);
        }

        if (isResolved) {
            // Resolved incidents never hold responders, even if one was just added.
            releaseResponders(updatedIncident.getAssignedResponders());
        } else if (wasResolved) {
            // Reopened: responders that were freed must be taken again.
            reassignResponders(updatedIncident.getAssignedResponders(), addedIDs);
        }

        incidentService.update(updatedIncident);
    }

    private void releaseResponders(List<Integer> responderIds) {
        for (int id : responderIds) {
            User user = userService.getById(id);

            // Only first responders have a status to reset.
            if (user != null && user.getUserType() == UserType.FirstResponder) {
                user.setStatus(CallStatus.Available);
                userService.updateUser(user);
            }
        }
    }

    private void reassignResponders(List<Integer> responderIds, List<Integer> alreadyHandled) {
        for (int id : responderIds) {
            // Newly added responders were already set to Responding above.
            if (alreadyHandled.contains(id)) continue;

            User user = userService.getById(id);
            if (user == null || user.getUserType() != UserType.FirstResponder) continue;

            if (user.getCallStatus() != CallStatus.Available) {
                throw new FirstResponderUnavailableException(
                        "First Responders must be available to be assigned to an Incident");
            }
            user.setStatus(CallStatus.Responding);
            userService.updateUser(user);
        }
    }
    private boolean usersChanged(List<Integer> addedIds, List<Integer>removedIds, Incident after, Incident before){

        //check for removed
        for (int currentResponder : before.getAssignedResponders()) {
            if(!after.getAssignedResponders().contains(currentResponder)){
                removedIds.add(currentResponder);
            }
        }

        //Check for added
        for(int currentResponder : after.getAssignedResponders()){
            if(!before.getAssignedResponders().contains(currentResponder)){
                addedIds.add(currentResponder);
            }
        }
        return !addedIds.isEmpty() || !removedIds.isEmpty();
    }

    /**
     * Updates the users that are assigned to an incident so that their status is set to responding.
     * @param incident
     */
    private void assignResponders(Incident incident){
        for (Integer userId: incident.getAssignedResponders()) {
            User user = userService.getById(userId);
            user.setStatus(CallStatus.Responding);
            userService.updateUser(user);
        }
    }

    /**
     * Function takes an updated incident and the original incident and check which First Responders
     * were removed and which were added and updates their status to either Available or Responder.
     */
    private void updateFirstResponders(List<Integer> removedIDs, List<Integer> addedIDs){
        //update status for added users. They must have been available
        for(int currentID : addedIDs){
            User user = userService.getById(currentID);
            if(user.getCallStatus() != CallStatus.Available){
                throw new FirstResponderUnavailableException("First Responders must be available to be assigned to an Incident");
            }else{
                user.setStatus(CallStatus.Responding);
                userService.updateUser(user);
            }
        }

        //update status for removed users
        for(int currentID : removedIDs){
            User user =  userService.getById(currentID);
            user.setStatus(CallStatus.Available);
            userService.updateUser(user);
        }
    }

    private void checkRespondersAvailable(List<Integer> users){
        for (int userId : users){
            User user = userService.getById(userId);
            if(user==null){throw new IllegalArgumentException("User "+ userId + " does not exist");}
            if(user.getUserType() != UserType.FirstResponder){
                throw new UserTypeMismatchException("User must be type First responder not " + user.getUserType());
            }
            if(user.getUserType() == UserType.FirstResponder && user.getCallStatus() != CallStatus.Available){
                throw new FirstResponderUnavailableException("First Responders must be available to be assigned to an incident");
            }
        }
    }
}
