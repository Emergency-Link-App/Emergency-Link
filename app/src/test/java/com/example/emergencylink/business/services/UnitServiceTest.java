package com.example.emergencylink.business.services;

import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.Exceptions.InvalidUnitException;
import com.example.emergencylink.Exceptions.UnitDoesNotExistException;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.persistence.fake.StubUnitRepository;

import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.util.ArrayList;

public class UnitServiceTest {

    /**
     * Test if a proper unit can be added to persistence reliably
     */
    @Test
    public void addGoodUnitTest(){
        UnitService unitService = initService();

        // add 1 unit
        assertNotNull(unitService.add(new Unit(0, "Alpha Unit", IncidentType.FIRE, "Sector 4")));
    }

    /**
     * Test if proper units can be added to persistence reliably
     */
    @Test
    public void addMultiGoodUnitTest(){
        UnitService unitService = initService();
        int numAdded = 3;
        int expected = unitService.getAll().size() + numAdded;

        unitService.add(new Unit(0, "Alpha Unit", IncidentType.FIRE, "Sector 1"));
        unitService.add(new Unit(0, "Bravo Unit", IncidentType.EMT, "Sector 2"));
        unitService.add(new Unit(0, "Charlie Unit", IncidentType.POLICE, "Sector 3"));

        // add multiple units
        int actual = unitService.getAll().size();
        assertEquals(expected, actual);
    }

    /**
     * Test if new unit IDs are unique and auto-assigned correctly
     */
    @Test
    public void newUnitGetsUniqueId(){
        UnitService unitService = initService();

        Unit unit1 = unitService.add(new Unit(0, "Alpha Unit", IncidentType.FIRE, "Sector 1"));
        Unit unit2 = unitService.add(new Unit(0, "Bravo Unit", IncidentType.EMT, "Sector 2"));

        assertNotEquals(unit1.getId(), unit2.getId());
    }

    /**
     * Test for adding a null unit
     */
    @Test(expected = IllegalArgumentException.class)
    public void nullUnitTest(){
        UnitService unitService = initService();

        // adding null unit
        unitService.add(null);
    }

    /**
     * Test for adding a unit that already has an assigned ID
     */
    @Test(expected = IllegalArgumentException.class)
    public void unitAlreadyHasIdTest(){
        UnitService unitService = initService();
        Unit unit = new Unit(1, "Alpha Unit", IncidentType.FIRE, "Sector 1");

        // adding unit with pre-assigned ID
        unitService.add(unit);
    }

    /**
     * Test for adding an invalid unit throwing InvalidUnitException
     */
    @Test(expected = InvalidUnitException.class)
    public void invalidUnitAddTest(){
        UnitService unitService = initService();
        Unit unit = new Unit(0, "", null, "");

        // adding invalid unit attributes
        unitService.add(unit);
    }

    /**
     * Test if a bad unit ID throws errors as expected on getById
     */
    @Test(expected = InvalidIdException.class)
    public void invalidGetUnitIdTest(){
        UnitService unitService = initService();

        // search invalid ID
        unitService.getById(-1);
    }

    /**
     * Test if a unit that does not exist returns null on getById
     */
    @Test
    public void invalidGetUnitNullTest(){
        UnitService unitService = initService();

        // search ID that does not exist
        assertNull(unitService.getById(100000));
    }

    /**
     * Test fetching an existing unit by its ID
     */
    @Test
    public void getByIdGoodTest(){
        UnitService unitService = initService();
        Unit added = unitService.add(new Unit(0, "Alpha Unit", IncidentType.FIRE, "Sector 1"));

        Unit retrieved = unitService.getById(added.getId());
        assertNotNull(retrieved);
        assertEquals(added.getId(), retrieved.getId());
        assertEquals("Alpha Unit", retrieved.getUnitName());
    }

    /**
     * Test updating an existing unit successfully
     */
    @Test
    public void updateGoodUnitTest(){
        UnitService unitService = initService();
        Unit added = unitService.add(new Unit(0, "Alpha Unit", IncidentType.FIRE, "Sector 1"));

        added.setUnitName("Updated Alpha");
        added.setAssignedLocation("Sector 5");
        unitService.update(added);

        Unit updated = unitService.getById(added.getId());
        assertEquals("Updated Alpha", updated.getUnitName());
        assertEquals("Sector 5", updated.getAssignedLocation());
    }

    /**
     * Test updating a null unit throws exception
     */
    @Test(expected = IllegalArgumentException.class)
    public void updateNullUnitTest(){
        UnitService unitService = initService();
        unitService.update(null);
    }

    /**
     * Test updating a unit that does not exist throws UnitDoesNotExistException
     */
    @Test(expected = UnitDoesNotExistException.class)
    public void updateUnitDoesNotExistTest(){
        UnitService unitService = initService();
        Unit unit = new Unit(999, "Ghost Unit", IncidentType.FIRE, "Nowhere");

        unitService.update(unit);
    }

    /**
     * Test updating a unit with a negative ID throws InvalidIdException
     */
    @Test(expected = InvalidIdException.class)
    public void updateNegativeIdTest(){
        UnitService unitService = initService();
        Unit unit = new Unit(-1, "Bad Unit", IncidentType.FIRE, "Nowhere");

        unitService.update(unit);
    }

    /**
     * Helper method that instantiates a UnitService class
     * @return instance of UnitService
     */
    private UnitService initService(){
        return new UnitService(new StubUnitRepository());
    }
}