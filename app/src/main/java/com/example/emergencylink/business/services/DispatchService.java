package com.example.emergencylink.business.services;
import com.example.emergencylink.Exceptions.FirstResponderUnavailableException;
import com.example.emergencylink.Exceptions.IdAlreadyExists;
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
     * dispatch an incident to an available first responder
     * @param incident to dispatch to first responder
     * @return the incident that was dispatched
     * @throws IllegalArgumentException for null incidents
     * @throws InvalidIncidentException when Information about Incident is invalidated
     */
    public Incident dispatchIncident(Incident incident) throws IllegalArgumentException, InvalidIncidentException {

        if(incident == null) throw new IllegalArgumentException("Incident must not be null");

        //check if the incident was already assigned
        if(incident.getAssignedResponders().isEmpty()){

            //get an available responder (the first one on the list)
            ArrayList<User> firstResponders = (ArrayList<User>) userService.findUsers(UserType.FirstResponder, CallStatus.Available, null);

            //TODO do something if there are no first responders to assign
            //make sure the list isn't empty
            if(!firstResponders.isEmpty()){

                // assign that first responder to the incident
                incidentService.assignFirstResponder(incident, firstResponders.get(0).getId());
            }

            //add the incident to persistence
            incidentService.add(incident);

            return incident;

            //TODO always empty for now, cant assign anyone in the UI
            //when the UI is updated, update this
        }else{
            return null;
        }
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
        usersChanged(addedIDs, removedIDs, updatedIncident, oldIncident);

        //Checks only: nothing is written yet, so a failure here changes nothing.
        checkCanAssign(updatedIncident, addedIDs, wasResolved && !isResolved);

        //Validating and saving the incident. If this throws, no responder is touched.
        incidentService.update(updatedIncident);

        //The incident is saved, so now update the responders' statuses.
        applyResponderStatuses(updatedIncident, removedIDs, addedIDs, wasResolved, isResolved);
    }

    // Read-only: makes sure every responder that is about to be taken is available.
    private void checkCanAssign(Incident updated, List<Integer> addedIDs, boolean reopening) {
        // Newly added responders must exist, be first responders and be available.
        checkRespondersAvailable(addedIDs);

        if (reopening) {
            // Existing responders were released when the incident was resolved,
            // so they must be free again before it can reopen.
            List<Integer> existing = new ArrayList<>(updated.getAssignedResponders());
            existing.removeAll(addedIDs);
            checkRespondersAvailable(existing);
        }
    }

    // Sets responder statuses once the incident has been saved.
    private void applyResponderStatuses(Incident updated, List<Integer> removedIDs,
                                        List<Integer> addedIDs, boolean wasResolved,
                                        boolean isResolved) {
        // Responders taken off the incident are free again.
        setResponderStatus(removedIDs, CallStatus.Available);

        if (isResolved) {
            // A resolved incident holds nobody.
            setResponderStatus(updated.getAssignedResponders(), CallStatus.Available);
        } else if (wasResolved) {
            // Reopened: everyone on the incident is busy again.
            setResponderStatus(updated.getAssignedResponders(), CallStatus.Responding);
        } else {
            setResponderStatus(addedIDs, CallStatus.Responding);
        }
    }

    private void setResponderStatus(List<Integer> userIds, CallStatus status) {
        for (int id : userIds) {
            User user = userService.getById(id);

            // Only first responders have a status.
            if (user != null && user.getUserType() == UserType.FirstResponder) {
                user.setStatus(status);
                userService.updateUser(user);
            }
        }
    }
    private void usersChanged(List<Integer> addedIds, List<Integer>removedIds, Incident after, Incident before){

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
