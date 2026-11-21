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
 * Ex: Create Incident checks if a new request can be created (it cannot be created as resolved)
 * and keeps the assigned responders' statuses in step with the incident.
 *
 */
public class DispatchService {
    private final IncidentService incidentService;
    private final UserService userService;
    private final HistoryService historyService;

    /**
     * Creates the service.
     * @param incidentService used to save, load and delete incidents
     * @param userService used to look up and update responders
     * @param incidentHistory used to record what happened to an incident
     */
    public DispatchService(IncidentService incidentService, UserService userService, HistoryService incidentHistory){
        this.userService = userService;
        this.incidentService = incidentService;
        this.historyService = incidentHistory;
    }

    /**
     * Creates a new incident with any assigned responders on it.
     * <p>
     * Order matters: the responders are checked first (nothing is written if one is not
     * available), then the incident is saved, then each responder's status is set to
     * Responding, and last a history entry is recorded.
     *
     * @param incident the new incident; must not be resolved and must not have an id yet
     * @param sessionToken the logged-in user creating it (recorded in history)
     * @return the saved incident
     * @throws IllegalArgumentException if incident or sessionToken is null, or an assigned responder does not exist
     * @throws InvalidIncidentException if the status is null, the incident is resolved, or its data is invalid
     * @throws UserTypeMismatchException if an assigned user is not a first responder
     * @throws FirstResponderUnavailableException if an assigned responder is not Available
     * @throws IllegalStateException if the incident could not be saved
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
        if (createdIncident == null) {
            throw new IllegalStateException("Incident could not be saved");
        }
        setResponderStatus(incident.getAssignedResponders(), CallStatus.Responding);
        historyService.recordCreate(createdIncident, sessionToken);
        return createdIncident;
    }

    /**
     * Saves changes to an existing incident and keeps responder statuses in step with it.
     * <p>
     * It compares who was held by the incident before the edit with who is held after it.
     * Responders only on the old version are freed (Available) and responders only on the new
     * version are taken (Responding). A resolved incident holds nobody, so resolving frees its
     * responders and re-opening it takes them again. New responders are checked first (nothing
     * is written if one is unavailable), then the incident is saved, then the statuses change,
     * and last a history entry is recorded.
     *
     * @param updatedIncident the edited incident; its id must match a stored incident
     * @param sessionToken the logged-in user making the edit (recorded in history)
     * @throws IllegalArgumentException if updatedIncident or sessionToken is null, or a newly assigned responder does not exist
     * @throws com.example.emergencylink.Exceptions.InvalidIdException if the id is invalid
     * @throws IncidentDoesNotExistException if there is no such incident
     * @throws InvalidIncidentException if the edited data is invalid
     * @throws UserTypeMismatchException if a newly assigned user is not a first responder
     * @throws FirstResponderUnavailableException if a newly assigned responder is not Available
     * @throws IllegalStateException if the incident could not be saved
     */
    public void updateIncident(Incident updatedIncident, SessionToken sessionToken) {
        if (updatedIncident == null) {
            throw new IllegalArgumentException("Incident Must not be null");
        }
        if (sessionToken == null) {
            throw new IllegalArgumentException("Session Token must not be null");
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
        Incident saved = incidentService.update(updatedIncident);
        if (saved == null) {
            throw new IllegalStateException("Incident could not be saved");
        }

        // The incident is saved, so now update the responders' statuses.
        setResponderStatus(toFree, CallStatus.Available);
        setResponderStatus(toTake, CallStatus.Responding);
        historyService.recordEdit(updatedIncident, oldIncident, sessionToken, toTake, toFree);
    }

    /**
     * Deletes an unresolved incident and frees the responders who were on it.
     * @param id id of the incident to delete
     * @param sessionToken the logged-in user deleting it (recorded in history)
     * @throws IllegalArgumentException if sessionToken is null
     * @throws com.example.emergencylink.Exceptions.InvalidIdException for an invalid id
     * @throws IncidentDoesNotExistException if there is no such incident
     * @throws IllegalStateException if the incident is resolved, or could not be deleted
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

        Instant now = incidentService.delete(id);
        if (now == null) {
            // The repository did not delete it: leave the responders and history alone.
            throw new IllegalStateException("Incident could not be deleted");
        }
        setResponderStatus(toFree, CallStatus.Available);
        historyService.recordDelete(existing, sessionToken, now);
    }

    /**
     * Returns the ids of the responders an incident keeps busy: none if it is resolved,
     * otherwise everyone assigned to it.
     * @param incident the incident to look at
     * @return a new list of responder ids, empty for a resolved incident
     */
    private ArrayList<Integer> heldResponders(Incident incident) {
        if (incident.getStatus() == IncidentStatus.RESOLVED) {
            return new ArrayList<>();
        }
        return new ArrayList<>(incident.getAssignedResponders());
    }

    /**
     * Returns the ids that are in {@code from} but not in {@code minus}.
     * @param from the ids to start with
     * @param minus the ids to leave out
     * @return a new list; neither input is changed
     */
    private ArrayList<Integer> difference(List<Integer> from, List<Integer> minus) {
        ArrayList<Integer> result = new ArrayList<>(from);
        result.removeAll(minus);
        return result;
    }

    /**
     * Sets the call status of each given user. Ids that do not exist, and users who are not
     * first responders (only they have a status), are skipped without an error.
     * @param userIds ids of the users to update
     * @param status the status to give them
     */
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
     * Checks that every given user exists, is a first responder and is Available. Only reads
     * data; nothing is changed.
     * @param users ids of the users to check
     * @throws IllegalArgumentException if a user does not exist
     * @throws UserTypeMismatchException if a user is not a first responder
     * @throws FirstResponderUnavailableException if a first responder is not Available
     */
    private void checkRespondersAvailable(List<Integer> users){
        for (int userId : users){
            User user = userService.getById(userId);
            if(user==null){throw new IllegalArgumentException("User "+ userId + " does not exist");}
            if(user.getUserType() != UserType.FirstResponder){
                throw new UserTypeMismatchException("User must be type First responder not " + user.getUserType());
            }
            if(user.getCallStatus() != CallStatus.Available){
                throw new FirstResponderUnavailableException("First Responders must be available to be assigned to an incident");
            }
        }
    }


}
