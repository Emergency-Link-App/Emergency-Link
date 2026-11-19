package com.example.emergencylink.business.services;
import com.example.emergencylink.Exceptions.FirstResponderUnavailableException;
import com.example.emergencylink.Exceptions.IncidentDoesNotExistException;
import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.Exceptions.UserTypeMismatchException;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;
import java.time.Instant;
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
    private final HistoryService historyService;

    //constructor.
    public DispatchService(IncidentService incidentService, UserService userService, HistoryService incidentHistory){
        this.userService = userService;
        this.incidentService = incidentService;
        this.historyService = incidentHistory;
    }

    /**
     *
     * This function is used for creating an incident.
     */
    public Incident createIncident(Incident incident, SessionToken sessionToken){
        if(incident==null){
            throw new IllegalArgumentException("Incident must not be null");
        }
        if(sessionToken == null){
            throw new IllegalArgumentException("Session Token must not be null");
        }
        if(incident.getStatus()==null){
            throw new InvalidIncidentException(List.of("Status must not be null"));}
        if(incident.getStatus().equals(IncidentStatus.RESOLVED)){
            throw new InvalidIncidentException(List.of("New Incidents cannot be created as resolved"));
        }
        checkRespondersAvailable(incident.getAssignedResponders());
        //Incident is first added, then responder is assigned.
        Incident createdIncident = incidentService.add(incident);
        if(createdIncident != null && incident.getAssignedResponders()!=null){
            assignResponders(incident);
        }

        //if object is successfully saved create history entry.
        if(createdIncident !=null){
            historyService.recordCreate(createdIncident, sessionToken);
        }

        return createdIncident;
    }

    /*
     * This controls logic flow for Updating incidents and updates users and the incident as necessary.
     */
    public void updateIncident(Incident updatedIncident, SessionToken sessionToken) {
        if (updatedIncident == null) {
            throw new IllegalArgumentException("Incident Must not be null");
        }

        Incident oldIncident = incidentService.getById(updatedIncident.getId());
        if (oldIncident == null) {
            throw new IncidentDoesNotExistException(updatedIncident.getId());
        }

        // Only an unresolved incident holds responders. Compare who was held
        // before the edit with who is held after it.
        List<Integer> heldBefore = heldResponders(oldIncident);
        List<Integer> heldAfter = heldResponders(updatedIncident);

        ArrayList<Integer> toFree = difference(heldBefore, heldAfter);
        ArrayList<Integer> toTake = difference(heldAfter, heldBefore);

        // Checks only: nothing is written yet, so a failure here changes nothing.
        checkRespondersAvailable(toTake);

        //Validating and saving the incident. If this throws, no responder is touched.

        incidentService.update(updatedIncident);

        // The incident is saved, so now update the responders' statuses.
        setResponderStatus(toFree, CallStatus.Available);
        setResponderStatus(toTake, CallStatus.Responding);
        historyService.recordEdit(updatedIncident, oldIncident, sessionToken, toTake, toFree);
    }

    /**
     * Deletes an unresolved incident and frees the responders who were on it.
     * @throws com.example.emergencylink.Exceptions.InvalidIdException for an invalid id
     * @throws IncidentDoesNotExistException if there is no such incident
     * @throws IllegalStateException if the incident is resolved
     */
    public void deleteIncident(int id, SessionToken sessionToken) {
        if (sessionToken == null) {
            throw new IllegalArgumentException("Session Token must not be null");
        }

        Incident existing = incidentService.getById(id);   // throws InvalidIdException for id < 1
        if (existing == null) {
            throw new IncidentDoesNotExistException(id);
        }

        // Work out who to free before the incident is gone.
        List<Integer> toFree = heldResponders(existing);

        // Throws if the incident is resolved, so nobody's status is touched on a rejection.
        Instant now = incidentService.delete(id);
        setResponderStatus(toFree, CallStatus.Available);
        if(now != null){
            historyService.recordDelete(existing, sessionToken, now);
        }
    }

    // The responders in an incident keeps busy: none if it is resolved.
    private ArrayList<Integer> heldResponders(Incident incident) {
        if (incident.getStatus() == IncidentStatus.RESOLVED) {
            return new ArrayList<>();
        }
        return new ArrayList<>(incident.getAssignedResponders());
    }

    // Ids that are in "from" but not in "minus".
    private ArrayList<Integer> difference(List<Integer> from, List<Integer> minus) {
        ArrayList<Integer> result = new ArrayList<>(from);
        result.removeAll(minus);
        return result;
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
