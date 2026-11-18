package com.example.emergencylink.business.services;

import com.example.emergencylink.Exceptions.IdAlreadyExists;
import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.Exceptions.InvalidUnitException;
import com.example.emergencylink.Exceptions.UnitDoesNotExistException;
import com.example.emergencylink.business.validators.UnitValidator;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.persistence.interfaces.UnitRegistrationRepository;

import java.util.ArrayList;
import java.util.List;

public class UnitService {
    private final UnitRegistrationRepository unitRepo;
    private final UnitValidator unitValidator;

    public UnitService(UnitRegistrationRepository repo){
        this.unitRepo = repo;
        unitValidator = new UnitValidator();
    }

    /**
     * fetch an object with a given id from persistence
     *
     * @param id id of object
     * @return object with the given id, otherwise null
     * @throws IllegalArgumentException with invalid id
     */
    public Unit getById(int id){
        //id validation
        checkNegID(id);
        //search repo by ID for user
        return unitRepo.getById(id);
    }

    /**
     * fetch all created objects from persistence
     *
     * @return list containing all objects
     */
    public ArrayList<Unit> getAll() {
        return unitRepo.getAll();
    }

    /**Add Unit to persistence
     * @param unit unit to add
     * @return added unit if successful
     * @throws IllegalArgumentException with invalid objects
     * @throws InvalidUnitException when Information about Unit is invalidated
     * @throws IdAlreadyExists when unitId already exist in the system
     */
    public Unit add(Unit unit){
        if(unit == null) {throw new IllegalArgumentException("Unit is required");}
        if(unit.getId()!=0){throw new IllegalArgumentException("Unit already has been assigned an id, use update");}

        List<String> errors = unitValidator.validate(unit);
        if(!errors.isEmpty()) {
            throw new InvalidUnitException(errors);
        }
        return unitRepo.add(unit);
    }

    public void update(Unit unit) {
        if (unit == null) {
            throw new IllegalArgumentException("Unit is required.");
        }

        checkNegID(unit.getId());
        checkUnitDoesNotExist(unit.getId());

        List<String> errors = unitValidator.validate(unit);
        if (!errors.isEmpty()) {
            throw new InvalidUnitException(errors);
        }

        unitRepo.update(unit);
    }

    public ArrayList<Unit> find(IncidentType type){
        ArrayList<Unit> results = new ArrayList<>();
        for (Unit unit : getAll()) {
            if (type != null && unit.getUnitType() != type) continue;
            results.add(unit);
        }
        return results;
    }
    //===============================================
    //HELPERS
    //===============================================

    private void checkUnitDoesNotExist(int id){
        if(unitRepo.getById(id)==null){throw new UnitDoesNotExistException(id);}
    }

    private void checkNegID(int id){
        if(id<1){throw new InvalidIdException("Unit ID must be greater than 0");}
    }
}
