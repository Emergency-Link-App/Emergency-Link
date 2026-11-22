package com.example.emergencylink.persistence.interfaces;

import com.example.emergencylink.objects.Unit;
import java.util.ArrayList;

/**
 * Defines repository operations for registering and managing units.
 */
public interface UnitRegistrationRepository extends Repository<Unit>{

    /**
     * Adds a unit to the repository.
     *
     * @param unit the unit to add
     * @return the added unit
     */
    Unit add(Unit unit);

    /**
     * Retrieves a unit by its ID.
     *
     * @param id the unit ID
     * @return the matching unit
     */
    Unit getById(int id);

    /**
     * Retrieves all registered units.
     *
     * @return a list of all units
     */
    ArrayList<Unit> getAll();

    /**
     * Updates an existing unit.
     *
     * @param unit the unit containing updated information
     * @return the updated unit
     */
    Unit update(Unit unit);
}