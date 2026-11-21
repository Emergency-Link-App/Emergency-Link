package com.example.emergencylink.persistence.fake;

import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.persistence.interfaces.UnitRegistrationRepository;

import java.util.ArrayList;

public class StubUnitRepository implements UnitRegistrationRepository {
    private final ArrayList<Unit> units;
    private int lastId;
    public StubUnitRepository() {
        this.units = new ArrayList<>();
        this.lastId = 0;
        setupFakeData();
    }

    @Override
    public Unit add(Unit unit){
        this.units.add(unit);
        unit.setId(++lastId);
        return unit;
    }

    /**
     * retreives a unit by
     * @param id
     * @return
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
     * returns an iterable object of lists.
     */
    @Override
    public ArrayList<Unit> getAll() {
        return cloneList();
    }

    /**
     * Replaces the updated unit with the outdated unit
     * @param unit the unit with the updated attributes
     * @return unit the updated correct unit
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
     * Creates a deep copy of the arrayList.
     * @return
     */
    private ArrayList<Unit> cloneList(){
        ArrayList<Unit> newList = new ArrayList<>();
        for(Unit unit : units){
            newList.add(new Unit(unit));
        }
        return newList;
    }

    private void setupFakeData(){
        Unit testUnit = new Unit( 0,"Test name", IncidentType.FIRE, "Location");

        testUnit.addAssignedResponder(1);
        testUnit.addAssignedResponder(7);

        Unit testUnit2= new Unit( 2,"Test name", IncidentType.EMT, "Location");

        testUnit2.addAssignedResponder(3);
        this.add(testUnit);
        this.add(testUnit2);
    }
}
