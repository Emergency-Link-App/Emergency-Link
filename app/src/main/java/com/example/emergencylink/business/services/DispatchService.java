package com.example.emergencylink.business.services;
import com.example.emergencylink.Exceptions.AccessDeniedException;
import com.example.emergencylink.Exceptions.FirstResponderUnavailableException;
import com.example.emergencylink.Exceptions.IncidentDoesNotExistException;
import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.Exceptions.UserDoesNotExistException;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.FirstResponder;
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


    public DispatchService(IncidentService incidentService, UserService userService){
        this.userService = userService;
        this.incidentService = incidentService;
    }


    public Incident createIncident(Incident incident, User submitter){
        if(submitter == null) { throw new IllegalArgumentException("Submitter must not be null");}
        if(incident == null) { throw new IllegalArgumentException("Incident must not be null");}
        User user = userService.getById(submitter.getId());
        if(user==null){
            throw new UserDoesNotExistException("User:" + submitter.getId() + " does not exist");
        }
        if(user.getUserType() != UserType.Dispatcher
                && user.getUserType()  != UserType.Admin){
            throw new AccessDeniedException("User must be a Dispatcher or Admin to create a new incident");
        }
        if(incident.getStatus()==null){
            throw new InvalidIncidentException("Status must not be null");}
        if(incident.getStatus().equals(IncidentStatus.RESOLVED)){
            throw new InvalidIncidentException("New Incidents cannot be created as resolved");
        }
        return incidentService.add(incident);
    }

    public void updateIncident(Incident updatedIncident, User submitter){

        Incident oldIncident = incidentService.getById(updatedIncident.getId());
        if(updatedIncident == null){
            throw new IllegalArgumentException("Must supply copy of incident before changes.");
        }
        if(oldIncident == null){
            throw new IncidentDoesNotExistException( updatedIncident.getId());
        }
        if(submitter == null){
            throw new IllegalArgumentException("User submitting request must not be null.");
        }
        User user = userService.getById(submitter.getId());
        if(user ==null){
            throw new AccessDeniedException("User does not exist.");
        }

        if(!oldIncident.getAssignedResponders().equals(updatedIncident.getAssignedResponders())){
            updateFirstResponder(oldIncident, updatedIncident);
        }
        incidentService.update(updatedIncident);

    }

    private void updateFirstResponder(Incident before, Incident after){
        List<Integer> removedIDs = new ArrayList<>();
        List<Integer> addedIDs = new ArrayList<>();

        //check for removed
        for (int currentResponder : before.getAssignedResponders()) {
            if(!after.getAssignedResponders().contains(currentResponder)){
                removedIDs.add(currentResponder);
            }
        }

        //Check for added
        for(int currentResponder : after.getAssignedResponders()){
            if(!before.getAssignedResponders().contains(currentResponder)){
                addedIDs.add(currentResponder);
            }
        }

        //update status for added users. They must have been available
        for(int currentID : addedIDs){
            FirstResponder user = (FirstResponder)userService.getById(currentID);
            if(user.getStatus() != CallStatus.Available){
                throw new FirstResponderUnavailableException("First Responders must be available to be assigned to an Incident");
            }else{
                user.setStatus(CallStatus.Responding);
                userService.updateUser(user);
            }
        }

        //update status for removed users
        for(int currentID : removedIDs){
            FirstResponder user = (FirstResponder) userService.getById(currentID);
            user.setStatus(CallStatus.Available);
            userService.updateUser(user);
        }
    }
}
