package com.example.emergencylink.business.services;

import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.Exceptions.InvalidUnitException;
import com.example.emergencylink.Exceptions.UnitDoesNotExistException;
import com.example.emergencylink.business.validators.UnitValidator;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.persistence.interfaces.UnitRegistrationRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * Handles the rules for units (the response units, such as a fire or police unit, that can be
 * registered): validating a unit's data, checking ids, and looking units up.
 */
public class UnitService {
    private final UnitRegistrationRepository unitRepo;
    private final UnitValidator unitValidator;

    /**
     * Creates the service with the ability to see which units are on open incidents.
     * @param repo where units are stored
     */
    public UnitService(UnitRegistrationRepository repo){
        this.unitRepo = repo;
        this.unitValidator = new UnitValidator();
    }

    /**
     * Fetch a unit with a given id from persistence.
     *
     * @param id id of the unit
     * @return the unit with the given id, otherwise null
     * @throws InvalidIdException if the id is less than 1
     */
    public Unit getById(int id){
        //id validation
        checkNegID(id);
        //search repo by ID for the unit
        return unitRepo.getById(id);
    }

    /**
     * Fetch all units that have not been deleted. Deleted units are kept in persistence so
     * incidents that used them still work, but they are hidden from every list.
     *
     * @return list containing all units that are not deleted
     */
    public ArrayList<Unit> getAll() {
        ArrayList<Unit> units = new ArrayList<>();
        for (Unit unit : unitRepo.getAll()) {
            if (!unit.isDeleted()) units.add(unit);
        }
        return units;
    }

    /**
     * Adds a unit to persistence after validating it. The id is assigned by the repository.
     * @param unit unit to add; must not have an id yet
     * @return the added unit
     * @throws IllegalArgumentException if the unit is null or already has an id (use update)
     * @throws InvalidUnitException when information about the unit is invalid; it carries every problem found or in another unit
     */
    public Unit add(Unit unit){
        if(unit == null) {throw new IllegalArgumentException("Unit is required");}
        if(unit.getId()!=Unit.NEW_ID){throw new IllegalArgumentException("Unit already has been assigned an id, use update");}

        List<String> errors = unitValidator.validate(unit);
        if(!errors.isEmpty()) {
            throw new InvalidUnitException(errors);
        }
        checkRespondersNotInAnotherUnit(unit);
        return unitRepo.add(unit);
    }

    /**
     * Soft deletes a unit: it is hidden from every list and its responders are released so they
     * can join another unit. The unit stays in persistence, so incidents that used it can still
     * find it with {@link #getById(int)}.
     * @param id id of the unit to delete
     * @throws InvalidIdException if the id is less than 1
     * @throws UnitDoesNotExistException if no unit has that id
     * @throws IllegalArgumentException if the unit is already deleted
     * @throws InvalidUnitException if the unit is currently responding to an incident
     */
    public void delete(int id){
        checkNegID(id);
        Unit unit = unitRepo.getById(id);
        if(unit == null){
            throw new UnitDoesNotExistException(id);
        }
        if(unit.isDeleted()){
            throw new IllegalArgumentException("Unit: " + id + " is already deleted");
        }
        if(unit.getCallStatus() == CallStatus.Responding){
            throw new InvalidUnitException("Cannot delete units that are currently responding to an incident");
        }
        unit.clearAssignedResponders();
        unit.setDeleted(true);
        unitRepo.update(unit);
    }

    /**
     * Saves changes to an existing unit after validating it.
     * @param unit the edited unit; its id must match a stored unit
     * @throws IllegalArgumentException if the unit is null
     * @throws InvalidIdException if the id is less than 1
     * @throws UnitDoesNotExistException if no unit has that id
     * @throws InvalidUnitException when information about the unit is invalid; it carries every problem found, or  in another unit
     * @throws InvalidUnitException responders changed while the unit is on an open incident
     * @throws InvalidUnitException if the unit has been deleted
     */
    public void update(Unit unit) {
        if (unit == null) {
            throw new IllegalArgumentException("Unit is required.");
        }

        checkNegID(unit.getId());
        checkUnitDoesNotExist(unit.getId());
        if (unitRepo.getById(unit.getId()).isDeleted()) {
            throw new InvalidUnitException("Unit has been deleted");
        }

        List<String> errors = unitValidator.validate(unit);
        if (!errors.isEmpty()) {
            throw new InvalidUnitException(errors);
        }
        checkRespondersNotInAnotherUnit(unit);
        checkResponderChangeNotWhileBusy(unit);
        unitRepo.update(unit);
    }

    /**
     * Finds units of a given incident type.
     * Loads all units and filters them here, not in the repository.
     * @param type only include units of this type, or null for every unit
     * @return a new list of matching units, empty if none match
     */
    public ArrayList<Unit> find(IncidentType type){
        ArrayList<Unit> results = new ArrayList<>();
        for (Unit unit : getAll()) {
            if (type != null && unit.getUnitType() != type) continue;
            results.add(unit);
        }
        return results;
    }

    /**
     * Finds the responders who belong to a unit other than the given one. A responder can be in
     * only one unit, so these responders are not free to be added to this unit.
     * @param unitId the unit being added or edited (use NEW_ID for a unit that is not saved yet)
     * @return responder id mapped to the name of the unit they are in
     */
    public Map<Integer, String> getRespondersInOtherUnits(int unitId) {
        Map<Integer, String> taken = new HashMap<>();
        for (Unit other : getAll()) {
            if (other.getId() == unitId) continue;   // a unit may keep its own members
            for (int responderId : other.getAssignedResponders()) {
                taken.put(responderId, other.getUnitName());
            }
        }
        return taken;
    }

    /**
     * Finds the unit a first responder belongs to. A responder is in at most one unit.
     * @param responderId id of the first responder
     * @return the unit, or null if the responder is not in any unit
     */
    public Unit findByResponder(int responderId) {
        for (Unit unit : getAll()) {
            if (unit.getAssignedResponders().contains(responderId)) {
                return unit;
            }
        }
        return null;
    }
    //===============================================
    //HELPERS
    //===============================================

    /**
     * Makes sure a unit with this id is stored.
     * @param id the id to look for
     * @throws UnitDoesNotExistException if no unit has that id
     */
    private void checkUnitDoesNotExist(int id){
        if(unitRepo.getById(id)==null){throw new UnitDoesNotExistException(id);}
    }

    /**
     * Rejects ids that cannot belong to a stored unit. Ids start above NEW_ID, so zero and
     * negative values are both invalid.
     * @param id the id to check
     * @throws InvalidIdException if the id is less than 1
     */
    private void checkNegID(int id){
        if(id <= Unit.NEW_ID){throw new InvalidIdException("Unit ID must be greater than 0");}
    }

    /**
     * Rejects a unit that contains a responder who already belongs to a different unit.
     * @param unit the unit about to be saved
     * @throws InvalidUnitException listing each responder that is already in another unit
     */
    private void checkRespondersNotInAnotherUnit(Unit unit) {
        Map<Integer, String> taken = getRespondersInOtherUnits(unit.getId());
        List<String> errors = new ArrayList<>();
        for (int responderId : unit.getAssignedResponders()) {
            if (taken.containsKey(responderId)) {
                errors.add("Responder " + responderId + " is already in unit \"" + taken.get(responderId) + "\"");
            }
        }
        if (!errors.isEmpty()) {
            throw new InvalidUnitException(errors);
        }
    }

    /**
     * Rejects changing the responders of a unit that is on an unresolved incident, because
     * those responders are busy with it. Other edits (name, location) are still allowed, and a
     * unit whose incident is resolved can be edited freely.
     * @param unit the edited unit
     * @throws InvalidUnitException if the unit is on an open incident and its responders changed
     */
    private void checkResponderChangeNotWhileBusy(Unit unit) {
        if (unit.getCallStatus() == null) return;

        Unit stored = unitRepo.getById(unit.getId());
        if (stored == null) return;

        // Same members before and after: nothing to refuse.
        if (new HashSet<>(stored.getAssignedResponders())
                .equals(new HashSet<>(unit.getAssignedResponders()))) {
            return;
        }
        if(unit.getCallStatus() == CallStatus.Responding){
            throw new InvalidUnitException("Cannot edit units that are currently responding to an incident");
        }
    }
}