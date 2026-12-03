package com.example.emergencylink.business.services;

import com.example.emergencylink.Exceptions.FirstResponderUnavailableException;
import com.example.emergencylink.Exceptions.IncidentDoesNotExistException;
import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.Exceptions.UnitDoesNotExistException;
import com.example.emergencylink.business.util.UnitAvailability;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.persistence.query.IncidentQuery;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles the logic of dispatching: which unit goes to which incident, and keeping the call
 * status of the unit's first responders in step with it.
 * <p>
 * An incident holds a unit while it is not resolved. Holding a unit sets every first responder
 * in that unit to Responding; releasing it (resolving, unassigning, swapping or deleting) sets
 * them back to Available.
 */
public class DispatchService {
    private final IncidentService incidentService;
    private final UserService userService;
    private final UnitService unitService;
    private final HistoryService historyService;

    /**
     * Creates the service.
     * @param incidentService used to save, load and delete incidents
     * @param userService used to look up and update responders
     * @param unitService used to look up units and their members
     * @param incidentHistory used to record what happened to an incident
     */
    public DispatchService(IncidentService incidentService, UserService userService,
                           UnitService unitService, HistoryService incidentHistory){
        this.incidentService = incidentService;
        this.userService = userService;
        this.unitService = unitService;
        this.historyService = incidentHistory;
    }

    /**
     * Creates a new incident, optionally with a unit assigned.
     * <p>
     * Order matters: the unit is checked first (nothing is written if it cannot be sent), then
     * the incident is saved, then the unit's responders are set to Responding, and last a
     * history entry is recorded.
     *
     * @param incident the new incident; must not be resolved and must not have an id yet
     * @param sessionToken the logged-in user creating it (recorded in history)
     * @return the saved incident
     * @throws IllegalArgumentException if incident or sessionToken is null
     * @throws InvalidIncidentException if the status is null, the incident is resolved, its data
     *         is invalid, or the unit's type does not match the incident's type
     * @throws UnitDoesNotExistException if the assigned unit does not exist
     * @throws FirstResponderUnavailableException if the unit has no first responders, or one of
     *         them is not Available
     * @throws IllegalStateException if the incident could not be saved
     */
    public Incident createIncident(Incident incident, SessionToken sessionToken){
        if(incident==null){throw new IllegalArgumentException("Incident must not be null");}
        if(sessionToken == null){throw new IllegalArgumentException("Session Token must not be null");}
        if(incident.getStatus()==null){throw new InvalidIncidentException(List.of("Status must not be null"));}
        if(incident.getStatus().equals(IncidentStatus.RESOLVED)){throw new InvalidIncidentException(List.of("New Incidents cannot be created as resolved"));}

        // Checks only: nothing is written yet.
        checkUnitExistsAndMatches(incident);
        if (incident.getAssignedUnitId() != Incident.NO_UNIT) {
            checkUnitAvailable(incident.getAssignedUnitId());
        }

        // The incident is first saved, then the unit's responders are sent.
        Incident createdIncident = incidentService.add(incident);
        if (createdIncident == null) {
            throw new IllegalStateException("Incident could not be saved");
        }
        setUnitStatus(createdIncident.getAssignedUnitId(), CallStatus.Responding);
        historyService.recordCreate(createdIncident, sessionToken);
        return createdIncident;
    }

    /**
     * Saves changes to an existing incident and keeps responder statuses in step with it.
     * <p>
     * It compares the unit the incident held before the edit with the unit it holds after it.
     * A unit only on the old version is released (its responders become Available) and a unit
     * only on the new version is taken (its responders become Responding). A resolved incident
     * holds no unit, so resolving releases its unit and re-opening takes it again. The new unit
     * is checked first (nothing is written if it cannot be sent), then the incident is saved,
     * then the statuses change, and last a history entry is recorded.
     *
     * @param updatedIncident the edited incident; its id must match a stored incident
     * @param sessionToken the logged-in user making the edit (recorded in history)
     * @throws IllegalArgumentException if updatedIncident or sessionToken is null
     * @throws com.example.emergencylink.Exceptions.InvalidIdException if the id is invalid
     * @throws IncidentDoesNotExistException if there is no such incident
     * @throws InvalidIncidentException if the data is invalid or the unit's type does not match
     * @throws UnitDoesNotExistException if the assigned unit does not exist
     * @throws FirstResponderUnavailableException if a newly taken unit has no first responders
     *         or one of them is not Available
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

        // Whatever unit is listed must exist and fit the incident's type.
        checkUnitExistsAndMatches(updatedIncident);

        // Only an unresolved incident holds a unit.
        int heldBefore = heldUnit(oldIncident);
        int heldAfter = heldUnit(updatedIncident);
        int toRelease = (heldBefore != heldAfter) ? heldBefore : Incident.NO_UNIT;
        int toTake = (heldAfter != heldBefore) ? heldAfter : Incident.NO_UNIT;

        // Checks only: nothing is written yet, so a failure here changes nothing.
        if (toTake != Incident.NO_UNIT) {
            checkUnitAvailable(toTake);
        }

        // Validating and saving the incident. If this throws, no responder is touched.
        Incident saved = incidentService.update(updatedIncident);
        if (saved == null) {
            throw new IllegalStateException("Incident could not be saved");
        }

        // The incident is saved, so now update the responders' statuses.
        setUnitStatus(toRelease, CallStatus.Available);
        setUnitStatus(toTake, CallStatus.Responding);
        historyService.recordEdit(updatedIncident, oldIncident, sessionToken,
                unitName(toTake), unitName(toRelease));
    }

    /**
     * Deletes an unresolved incident and releases its unit.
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

        // Work out which unit to release before the incident is gone.
        int toRelease = heldUnit(existing);

        Instant now = incidentService.delete(id);
        if (now == null) {
            // The repository did not delete it: leave the responders and history alone.
            throw new IllegalStateException("Incident could not be deleted");
        }
        setUnitStatus(toRelease, CallStatus.Available);
        historyService.recordDelete(existing, sessionToken, now);
    }

    /**
     * Lists the units that can be chosen for an incident of the given type: units of that type
     * that are available now, plus the unit the incident being edited already has.
     * @param type only include units of this type, or null for every type
     * @param keepUnitId the unit the incident being edited already holds, or
     *        {@link Incident#NO_UNIT}; it stays in the list even though its responders are busy
     * @return a new list of selectable units
     */
    public List<Unit> getAvailableUnits(IncidentType type, int keepUnitId) {
        List<Unit> result = new ArrayList<>();
        for (Unit unit : unitService.find(type)) {
            boolean isKept = keepUnitId != Incident.NO_UNIT && unit.getId() == keepUnitId;
            if (isKept || UnitAvailability.isAvailable(unit, userService)) {
                result.add(unit);
            }
        }
        return result;
    }

    /**
     * Finds the incidents assigned to the unit a first responder belongs to.
     * @param responderId id of the first responder
     * @param limit max number of incidents to return, or null for no limit
     * @return the incidents, empty if the responder is not in a unit
     * @throws IllegalArgumentException if the id is less than 1 or the limit is not above 0
     */
    public List<Incident> findIncidentsByResponder(int responderId, Integer limit) {
        if (responderId < 1) throw new IllegalArgumentException("user ID must be greater than 0");
        if (limit != null && limit <= 0) throw new IllegalArgumentException("Limit must be greater than 0 OR nil");

        Unit unit = unitService.findByResponder(responderId);
        if (unit == null) return new ArrayList<>();

        return incidentService.findIncidents(IncidentQuery.BuilderFactory()
                .withAssignedUnit(unit.getId())
                .withLimit(limit)
                .build());
    }

    // ===============================================
    // HELPERS
    // ===============================================

    /** The unit an incident keeps busy: none if it is resolved, otherwise its assigned unit. */
    private int heldUnit(Incident incident) {
        return incident.getStatus() == IncidentStatus.RESOLVED
                ? Incident.NO_UNIT : incident.getAssignedUnitId();
    }

    /** The unit's name for the history entry, or null when there is no unit. */
    private String unitName(int unitId) {
        if (unitId == Incident.NO_UNIT) return null;
        Unit unit = unitService.getById(unitId);
        return unit == null ? null : unit.getUnitName();
    }

    /**
     * Checks that the incident's unit (if any) exists and is the right type for the incident.
     * @throws UnitDoesNotExistException if there is no such unit
     * @throws InvalidIncidentException if the unit's type differs from the incident's type
     */
    private void checkUnitExistsAndMatches(Incident incident) {
        int unitId = incident.getAssignedUnitId();
        if (unitId == Incident.NO_UNIT) return;

        Unit unit = unitService.getById(unitId);
        if (unit == null) {
            throw new UnitDoesNotExistException(unitId);
        }
        if (incident.getType() != null && unit.getUnitType() != incident.getType()) {
            throw new InvalidIncidentException(List.of("Unit " + unit.getUnitName() + " is a "
                    + unit.getUnitType().getDisplayValue() + " unit and cannot respond to a "
                    + incident.getType().getDisplayValue() + " incident"));
        }
    }

    /**
     * Checks that the unit can be sent: it has first responders and all are Available.
     * Only reads data; nothing is changed.
     * @throws FirstResponderUnavailableException if the unit cannot be sent
     */
    private void checkUnitAvailable(int unitId) {
        Unit unit = unitService.getById(unitId);
        if (unit == null) {
            throw new UnitDoesNotExistException(unitId);
        }
        if (!UnitAvailability.hasResponders(unit)) {
            throw new FirstResponderUnavailableException(
                    "Unit " + unit.getUnitName() + " has no first responders assigned");
        }
        if (!UnitAvailability.isAvailable(unit, userService)) {
            throw new FirstResponderUnavailableException(
                    "Every first responder in unit " + unit.getUnitName() + " must be available");
        }
    }

    /**
     * Sets the call status of every first responder in a unit. Does nothing for NO_UNIT.
     * Members who no longer exist, or who are not first responders, are skipped.
     */
    private void setUnitStatus(int unitId, CallStatus status) {
        if (unitId == Incident.NO_UNIT) return;
        Unit unit = unitService.getById(unitId);
        if (unit == null) return;

        for (int responderId : unit.getAssignedResponders()) {
            User user = userService.getById(responderId);
            if (user != null && user.getUserType() == UserType.FirstResponder) {
                user.setStatus(status);
                userService.updateUser(user);
            }
        }
    }
}