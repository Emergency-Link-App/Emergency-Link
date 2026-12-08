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
import java.util.Set;

/**
 * Handles the logic of dispatching: which unit goes to which incident.
 * <p>
 * An incident holds a unit while it is not resolved, and that is what makes a unit (and its
 * responders) busy; see {@link UnitAvailability}. The stored call statuses of units and their
 * first responders are kept in step for display only: holding a unit sets them to Responding,
 * releasing it (resolving, unassigning, swapping or deleting) sets them back to Available. A
 * released unit is handed to the most urgent queued incident of its type.
 */
public class DispatchService {
    private final IncidentService incidentService;
    private final UserService userService;
    private final UnitService unitService;
    private final HistoryService historyService;
    private final IncidentQueueService queueService;

    /**
     * Creates the service.
     * @param incidentService used to save, load and delete incidents
     * @param userService used to look up and update responders
     * @param unitService used to look up units and their members
     * @param incidentHistory used to record what happened to an incident
     */
    public DispatchService(IncidentService incidentService, UserService userService,
                           UnitService unitService, HistoryService incidentHistory,
                           IncidentQueueService queueService){
        this.incidentService = incidentService;
        this.userService = userService;
        this.unitService = unitService;
        this.historyService = incidentHistory;
        this.queueService = queueService;
    }

    /**
     * Creates a new incident, optionally with units assigned.
     * <p>
     * Every unit is checked first (nothing is written if one cannot be sent), then the incident is
     * saved, then every responder in every assigned unit is set to Responding, and last a history
     * entry is recorded.
     *
     * @param incident the new incident; must not be resolved and must not have an id yet
     * @param sessionToken the logged-in user creating it (recorded in history)
     * @return the saved incident
     * @throws IllegalArgumentException if incident or sessionToken is null
     * @throws InvalidIncidentException if the status is null, the incident is resolved, its data is
     *         invalid, or a unit's type does not match the incident's type
     * @throws UnitDoesNotExistException if an assigned unit does not exist
     * @throws FirstResponderUnavailableException if a unit has no first responders or is held by an open incident
     * @throws IllegalStateException if the incident could not be saved
     */
    public Incident createIncident(Incident incident, SessionToken sessionToken){
        if(incident==null){throw new IllegalArgumentException("Incident must not be null");}
        if(sessionToken == null){throw new IllegalArgumentException("Session Token must not be null");}
        if(incident.getStatus()==null){throw new InvalidIncidentException(List.of("Status must not be null"));}
        if(incident.getStatus().equals(IncidentStatus.RESOLVED)){throw new InvalidIncidentException(List.of("New Incidents cannot be created as resolved"));}

        // Checks only: nothing is written yet.
        ArrayList<Integer> unitIds = incident.getAssignedUnits();
        checkUnitsExistAndMatch(incident);
        Set<Integer> busy = UnitAvailability.busyUnitIds(incidentService.getAll());
        for (int unitId : unitIds) checkUnitAvailable(unitId, busy);

        Incident createdIncident = incidentService.add(incident);
        if (createdIncident == null) throw new IllegalStateException("Incident could not be saved");

        setUnitsStatus(unitIds, CallStatus.Responding);
        historyService.recordCreate(createdIncident, sessionToken);
        return createdIncident;
    }

    /**
     * Saves changes to an existing incident and keeps responder statuses in step with it.
     * <p>
     * It compares the units the incident held before the edit with the units it holds after.
     * Units only on the old version are released (their responders become Available) and units only
     * on the new version are taken (their responders become Responding). A resolved incident holds
     * no units, so resolving releases all of them and re-opening takes them again. Newly taken units
     * are checked first (nothing is written if one cannot be sent), then the incident is saved, then
     * the statuses change and a history entry is recorded. Last, every released unit is handed to
     * the most urgent queued incident of its type.
     *
     * @param updatedIncident the edited incident; its id must match a stored incident
     * @param sessionToken the logged-in user making the edit (recorded in history)
     * @throws IllegalArgumentException if updatedIncident or sessionToken is null
     * @throws com.example.emergencylink.Exceptions.InvalidIdException if the id is invalid
     * @throws IncidentDoesNotExistException if there is no such incident
     * @throws InvalidIncidentException if the data is invalid or a unit's type does not match
     * @throws UnitDoesNotExistException if an assigned unit does not exist
     * @throws FirstResponderUnavailableException if a newly taken unit has no first responders or is held by another open incident
     * @throws IllegalStateException if the incident could not be saved
     */
    public void updateIncident(Incident updatedIncident, SessionToken sessionToken) {
        if (updatedIncident == null) throw new IllegalArgumentException("Incident Must not be null");
        if (sessionToken == null) throw new IllegalArgumentException("Session Token must not be null");

        Incident oldIncident = incidentService.getById(updatedIncident.getId());
        if (oldIncident == null) throw new IncidentDoesNotExistException(updatedIncident.getId());

        checkUnitsExistAndMatch(updatedIncident);

        List<Integer> heldBefore = heldUnits(oldIncident);
        List<Integer> heldAfter = heldUnits(updatedIncident);
        ArrayList<Integer> toRelease = difference(heldBefore, heldAfter);
        ArrayList<Integer> toTake = difference(heldAfter, heldBefore);

        // Checks only: nothing is written yet, so a failure here changes nothing.
        Set<Integer> busy = UnitAvailability.busyUnitIds(incidentService.getAll());
        for (int unitId : toTake) checkUnitAvailable(unitId, busy);

        Incident saved = incidentService.update(updatedIncident);
        if (saved == null) throw new IllegalStateException("Incident could not be saved");

        setUnitsStatus(toRelease, CallStatus.Available);
        setUnitsStatus(toTake, CallStatus.Responding);
        historyService.recordEdit(updatedIncident, oldIncident, sessionToken,
                unitNames(toTake), unitNames(toRelease));

        assignFreedUnits(toRelease, sessionToken, updatedIncident.getId());
    }

    /**
     * Deletes an unresolved incident and releases all of its units, handing each to the most urgent
     * queued incident of its type.
     * @param id id of the incident to delete
     * @param sessionToken the logged-in user deleting it (recorded in history)
     * @throws IllegalArgumentException if sessionToken is null
     * @throws com.example.emergencylink.Exceptions.InvalidIdException for an invalid id
     * @throws IncidentDoesNotExistException if there is no such incident
     * @throws IllegalStateException if the incident is resolved, or could not be deleted
     */
    public void deleteIncident(int id, SessionToken sessionToken) {
        if (sessionToken == null) throw new IllegalArgumentException("Session Token must not be null");

        Incident existing = incidentService.getById(id);
        if (existing == null) throw new IncidentDoesNotExistException(id);

        ArrayList<Integer> toRelease = heldUnits(existing);

        Instant now = incidentService.delete(id);
        if (now == null) throw new IllegalStateException("Incident could not be deleted");
        setUnitsStatus(toRelease, CallStatus.Available);
        historyService.recordDelete(existing, sessionToken, now);
        assignFreedUnits(toRelease, sessionToken, id);
    }

    /**
     * Lists the units that can be chosen for an incident of the given type: units of that type that
     * are available now, plus the units the incident being edited already has.
     * @param type only include units of this type, or null for every type
     * @param keepUnitIds units the incident being edited already holds; they stay in the list even
     *        though their responders are busy or the unit has been deleted (use an empty list
     *        for a new incident)
     * @return a new list of selectable units
     */
    public List<Unit> getAvailableUnits(IncidentType type, List<Integer> keepUnitIds) {
        List<Unit> result = new ArrayList<>();
        Set<Integer> busy = UnitAvailability.busyUnitIds(incidentService.getAll());
        for (Unit unit : unitService.find(type)) {
            if (keepUnitIds.contains(unit.getId()) || UnitAvailability.isAvailable(unit, busy)) {
                result.add(unit);
            }
        }
        // A unit the incident already has stays selectable even if it has since been deleted,
        // so editing an old incident does not silently drop it.
        // find() never returns deleted units, so these are not already in the list.
        for (int unitId : keepUnitIds) {
            Unit kept = unitService.getById(unitId);
            if (kept != null && kept.isDeleted() && (type == null || kept.getUnitType() == type)) {
                result.add(kept);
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

    /**
     * Returns the units an incident keeps busy: none if it is resolved, otherwise all its units.
     * @param incident the incident to look at
     * @return a new list of unit ids
     */
    private ArrayList<Integer> heldUnits(Incident incident) {
        if (incident.getStatus() == IncidentStatus.RESOLVED) return new ArrayList<>();
        return incident.getAssignedUnits();
    }

    /** The unit's name for the history entry, or null when there is no unit. */
    private String unitName(int unitId) {
        if (unitId == Incident.NO_UNIT) return null;
        Unit unit = unitService.getById(unitId);
        return unit == null ? null : unit.getUnitName();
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
     * Looks up unit names for a history entry. Units that no longer exist are skipped.
     * @param unitIds the units to name
     * @return the names, in the same order
     */
    private List<String> unitNames(List<Integer> unitIds) {
        List<String> names = new ArrayList<>();
        for (int unitId : unitIds) {
            Unit unit = unitService.getById(unitId);
            if (unit != null) names.add(unit.getUnitName());
        }
        return names;
    }
    /**
     * Checks that every unit on the incident exists and is the right type for the incident.
     * @param incident the incident whose units are checked
     * @throws UnitDoesNotExistException if a unit does not exist
     * @throws InvalidIncidentException if a unit's type differs from the incident's type
     */
    private void checkUnitsExistAndMatch(Incident incident) {
        for (int unitId : incident.getAssignedUnits()) {
            Unit unit = unitService.getById(unitId);
            if (unit == null) throw new UnitDoesNotExistException(unitId);
            if (incident.getType() != null && unit.getUnitType() != incident.getType()) {
                throw new InvalidIncidentException(List.of("Unit " + unit.getUnitName() + " is a "
                        + unit.getUnitType().getDisplayValue() + " unit and cannot respond to a "
                        + incident.getType().getDisplayValue() + " incident"));
            }
        }
    }

    /**
     * Checks that the unit can be sent: it has first responders and no open incident holds it.
     * Only reads data; nothing is changed.
     * @param unitId the unit to check
     * @param busy ids of units held by unresolved incidents
     * @throws FirstResponderUnavailableException if the unit cannot be sent
     */
    private void checkUnitAvailable(int unitId, Set<Integer> busy) {
        Unit unit = unitService.getById(unitId);
        if (unit == null) {
            throw new UnitDoesNotExistException(unitId);
        }
        if (!UnitAvailability.hasResponders(unit)) {
            throw new FirstResponderUnavailableException(
                    "Unit " + unit.getUnitName() + " has no first responders assigned");
        }
        if (!UnitAvailability.isAvailable(unit, busy)) {
            throw new FirstResponderUnavailableException(
                    "Unit " + unit.getUnitName() + " is already assigned to an open incident");
        }
    }

    /**
     * Sets the call status of every first responder in each of the given units. Members who no
     * longer exist, or who are not first responders, are skipped.
     * @param unitIds the units to update
     * @param status the status to give their responders
     */
    private void setUnitsStatus(List<Integer> unitIds, CallStatus status) {
        for (int unitId : unitIds) {
            Unit unit = unitService.getById(unitId);
            if (unit == null) continue;
            for (int responderId : unit.getAssignedResponders()) {
                User user = userService.getById(responderId);
                if (user != null && user.getUserType() == UserType.FirstResponder) {
                    user.setStatus(status);
                    userService.updateUser(user);
                }
            }
            // Keep the unit's own status in step with its responders. Deleted units cannot be saved.
            if (!unit.isDeleted()) {
                unit.setCallStatus(status);
                unitService.update(unit);
            }
        }
    }


    /**
     * Hands each freed unit to the most urgent queued incident of the unit's type, if any.
     * The queue drops an incident as soon as it is saved with a unit, so each unit goes to a
     * different incident. Only units that are still available (not deleted, have responders and
     * are not held by another open incident) are handed out. The unit's responders are marked
     * Responding and a history entry is recorded for the incident that received it.
     * @param unitIds the units just released
     * @param sessionToken the logged-in user whose action freed the units
     * @param releasedBy the incident that released them; it is never handed its own units back
     */
    private void assignFreedUnits(List<Integer> unitIds, SessionToken sessionToken, int releasedBy) {
        if (unitIds.isEmpty()) return;
        Set<Integer> busy = UnitAvailability.busyUnitIds(incidentService.getAll());
        for (int unitId : unitIds) {
            Unit unit = unitService.getById(unitId);
            if (unit == null || unit.isDeleted() || !UnitAvailability.isAvailable(unit, busy)) continue;

            Incident next = queueService.nextFor(unit.getUnitType(), releasedBy);
            if (next == null) continue;

            Incident before = new Incident(next);
            next.addAssignedUnit(unitId);
            if (incidentService.update(next) == null) continue;
            busy.add(unitId);
            setUnitsStatus(List.of(unitId), CallStatus.Responding);
            historyService.recordEdit(next, before, sessionToken,
                    unitNames(List.of(unitId)), new ArrayList<>());
        }
    }
}
