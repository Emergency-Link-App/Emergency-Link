package com.example.emergencylink.persistence.fake;

import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.persistence.interfaces.UnitRegistrationRepository;

import java.util.ArrayList;

/**
 * Stub implementation of UnitRegistrationRepository.
 * Stores units in memory for testing and development.
 */
public class StubUnitRepository implements UnitRegistrationRepository {
    private final ArrayList<Unit> units;
    private int lastId;

    /**
     * Initializes the repository and loads sample units.
     */
    public StubUnitRepository() {
        this.units = new ArrayList<>();
        this.lastId = 0;
        setupFakeData();
    }

    /**
     * Adds a unit and assigns it the next available ID.
     *
     * @param unit the unit to add
     * @return the unit with its assigned ID
     */
    @Override
    public Unit add(Unit unit){
        this.units.add(unit);
        unit.setId(++lastId);
        return unit;
    }

    /**
     * Retrieves a unit by its ID.
     *
     * @param id the ID of the unit to retrieve
     * @return a copy of the matching unit, or null if it does not exist
     */
    @Override
    public Unit getById(int id) {
        for(Unit unit : units){
            if(unit.getId()==id) {
                return new Unit(unit);
            }
        }
        return null;
    }

    /**
     * Retrieves all units stored in the repository.
     *
     * @return an ArrayList containing copies of all units
     */
    @Override
    public ArrayList<Unit> getAll() {
        return cloneList();
    }

    /**
     * Replaces an existing unit with its updated version.
     *
     * @param unit the unit containing the updated attributes
     * @return the updated unit, or null if no matching unit exists
     */
    @Override
    public Unit update(Unit unit) {
        for (int i = 0; i < units.size(); i++) {
            if (units.get(i).getId() == unit.getId()) {
                units.set(i, unit);
                return unit;
            }
        }
        return null;
    }


    //===============================================
    //HELPERS
    //===============================================

    /**
     * Creates a deep copy of the unit list so modifications to the returned
     * units do not directly affect the repository's stored units.
     *
     * @return a new ArrayList containing copies of the units
     */
    private ArrayList<Unit> cloneList(){
        ArrayList<Unit> newList = new ArrayList<>();
        for(Unit unit : units){
            newList.add(new Unit(unit));
        }
        return newList;
    }

    // Adds sample units with assigned first responders.
    private void setupFakeData(){
        Unit testUnit = new Unit(0, "Engine 1", IncidentType.FIRE, "Location", CallStatus.Available);

        testUnit.addAssignedResponder(1);
        testUnit.addAssignedResponder(7);

        Unit testUnit2 = new Unit(0, "Medic 2", IncidentType.EMT, "Location",CallStatus.Available);

        testUnit2.addAssignedResponder(3);
        this.add(testUnit);
        this.add(testUnit2);
    }
}