package com.example.emergencylink.business.services;

import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.Exceptions.InvalidUnitException;
import com.example.emergencylink.Exceptions.UnitDoesNotExistException;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.persistence.fake.StubIncidentRepository;
import com.example.emergencylink.persistence.fake.StubUnitRepository;
import com.example.emergencylink.persistence.interfaces.UnitRegistrationRepository;

import static org.junit.Assert.assertNotEquals;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;


public class UnitServiceTest {

    private UnitRegistrationRepository mockUnitRepository;
    private UnitService mockUnitService;

    private StubIncidentRepository incidentRepo;
    // Create a mocked repository and UserService before each test
    @Before
    public void setup() {
        mockUnitRepository = mock(UnitRegistrationRepository.class);
        mockUnitService = new UnitService(mockUnitRepository);
    }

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
        UnitService unitService = mockUnitService;

        when(mockUnitRepository.add(null)).thenReturn(null);

        // adding null unit
        unitService.add(null);

        verifyNoInteractions(mockUnitRepository);

    }

    /**
     * Test for adding a unit that already has an assigned ID
     */
    @Test(expected = IllegalArgumentException.class)
    public void unitAlreadyHasIdTest(){
        UnitService unitService = mockUnitService;
        Unit unit = new Unit(1, "Alpha Unit", IncidentType.FIRE, "Sector 1");

        when(mockUnitRepository.add(unit)).thenReturn(null);

        // adding unit with pre-assigned ID
        unitService.add(unit);

        verifyNoInteractions(mockUnitRepository);
    }

    /**
     * Test for adding an invalid unit throwing InvalidUnitException
     */
    @Test(expected = InvalidUnitException.class)
    public void invalidUnitAddTest(){
        UnitService unitService = mockUnitService;
        Unit unit = new Unit(0, "", null, "");

        when(mockUnitRepository.add(unit)).thenReturn(null);

        // adding invalid unit attributes
        unitService.add(unit);

        verifyNoInteractions(mockUnitRepository);
    }

    /**
     * Test if a bad unit ID throws errors as expected on getById
     */
    @Test(expected = InvalidIdException.class)
    public void invalidGetUnitIdTest(){
        UnitService unitService = mockUnitService;

        when(mockUnitRepository.getById(-1)).thenReturn(null);

        // search invalid ID
        unitService.getById(-1);

        verifyNoInteractions(mockUnitRepository);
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
        UnitService unitService = mockUnitService;

        when(mockUnitRepository.update(null)).thenReturn(null);

        unitService.update(null);

        verifyNoInteractions(mockUnitRepository);
    }

    /**
     * Test updating a unit that does not exist throws UnitDoesNotExistException
     */
    @Test(expected = UnitDoesNotExistException.class)
    public void updateUnitDoesNotExistTest(){
        UnitService unitService = mockUnitService;
        Unit unit = new Unit(999, "Ghost Unit", IncidentType.FIRE, "Nowhere");

        when(mockUnitRepository.update(unit)).thenReturn(null);

        unitService.update(unit);

        verifyNoInteractions(mockUnitRepository);
    }

    /**
     * Test updating a unit with a negative ID throws InvalidIdException
     */
    @Test(expected = InvalidIdException.class)
    public void updateNegativeIdTest(){
        UnitService unitService = mockUnitService;
        Unit unit = new Unit(-1, "Bad Unit", IncidentType.FIRE, "Nowhere");

        when(mockUnitRepository.update(unit)).thenReturn(null);

        unitService.update(unit);

        verifyNoInteractions(mockUnitRepository);
    }
    @Test
    public void findByResponderReturnsTheUnitThatHasThem() {
        UnitService unitService = initService();
        Unit unit = new Unit(0, "Alpha Unit", IncidentType.FIRE, "Sector 1");
        unit.addAssignedResponder(50);
        Unit added = unitService.add(unit);

        assertEquals(added.getId(), unitService.findByResponder(50).getId());
    }

    @Test
    public void findByResponderReturnsNullWhenInNoUnit() {
        assertNull(initService().findByResponder(9999));
    }
    @Test(expected = InvalidUnitException.class)
    public void changingRespondersIsRefusedWhileUnitIsOnOpenIncident() {
        UnitService unitService = busyRuleService();
        Unit unit = addUnitWithResponders(unitService, "Alpha", 50, 51);
        putIncidentOnUnit(unit, IncidentStatus.IN_PROGRESS);

        Unit edited = unitService.getById(unit.getId());
        edited.addAssignedResponder(52);
        unitService.update(edited);
    }

    @Test
    public void removingARespondersIsRefusedAndMessageNamesTheIncident() {
        UnitService unitService = busyRuleService();
        Unit unit = addUnitWithResponders(unitService, "Alpha", 50, 51);
        Incident incident = putIncidentOnUnit(unit, IncidentStatus.NEW);

        Unit edited = unitService.getById(unit.getId());
        edited.removeAssignedResponder(51);
        try {
            unitService.update(edited);
            fail("Expected the responder change to be refused");
        } catch (InvalidUnitException e) {
            assertTrue(e.getMessage().contains("incident " + incident.getId()));
        }
    }

    @Test
    public void refusedChangeLeavesStoredRespondersUnchanged() {
        UnitService unitService = busyRuleService();
        Unit unit = addUnitWithResponders(unitService, "Alpha", 50, 51);
        putIncidentOnUnit(unit, IncidentStatus.IN_PROGRESS);

        Unit edited = unitService.getById(unit.getId());
        edited.removeAssignedResponder(50);
        try {
            unitService.update(edited);
            fail("Expected the responder change to be refused");
        } catch (InvalidUnitException expected) {
            // refused
        }

        assertEquals(2, unitService.getById(unit.getId()).getAssignedResponders().size());
    }

    @Test
    public void renamingIsAllowedWhileUnitIsOnOpenIncident() {
        UnitService unitService = busyRuleService();
        Unit unit = addUnitWithResponders(unitService, "Alpha", 50, 51);
        putIncidentOnUnit(unit, IncidentStatus.IN_PROGRESS);

        Unit edited = unitService.getById(unit.getId());
        edited.setUnitName("Alpha (renamed)");
        edited.setAssignedLocation("Sector 9");
        unitService.update(edited);

        Unit loaded = unitService.getById(unit.getId());
        assertEquals("Alpha (renamed)", loaded.getUnitName());
        assertEquals("Sector 9", loaded.getAssignedLocation());
    }

    @Test
    public void changingRespondersIsAllowedOnceTheIncidentIsResolved() {
        UnitService unitService = busyRuleService();
        Unit unit = addUnitWithResponders(unitService, "Alpha", 50, 51);
        Incident incident = putIncidentOnUnit(unit, IncidentStatus.IN_PROGRESS);
        incident.setStatus(IncidentStatus.RESOLVED);
        incidentRepo.update(incident);

        Unit edited = unitService.getById(unit.getId());
        edited.addAssignedResponder(52);
        unitService.update(edited);

        assertEquals(3, unitService.getById(unit.getId()).getAssignedResponders().size());
    }

    @Test
    public void changingRespondersIsAllowedWhenUnitIsNotOnAnyIncident() {
        UnitService unitService = busyRuleService();
        Unit unit = addUnitWithResponders(unitService, "Alpha", 50, 51);

        Unit edited = unitService.getById(unit.getId());
        edited.addAssignedResponder(52);
        unitService.update(edited);

        assertEquals(3, unitService.getById(unit.getId()).getAssignedResponders().size());
    }

    @Test
    public void anotherUnitsOpenIncidentDoesNotBlockTheChange() {
        UnitService unitService = busyRuleService();
        Unit busy = addUnitWithResponders(unitService, "Busy", 50);
        Unit free = addUnitWithResponders(unitService, "Free", 60);
        putIncidentOnUnit(busy, IncidentStatus.IN_PROGRESS);

        Unit edited = unitService.getById(free.getId());
        edited.addAssignedResponder(61);
        unitService.update(edited);

        assertEquals(2, unitService.getById(free.getId()).getAssignedResponders().size());
    }

    @Test
    public void ruleIsSkippedWhenServiceHasNoIncidentService() {
        UnitService unitService = initService();              // one-argument constructor
        Unit unit = addUnitWithResponders(unitService, "Alpha", 50);

        Unit edited = unitService.getById(unit.getId());
        edited.addAssignedResponder(51);
        unitService.update(edited);                           // no exception

        assertEquals(2, unitService.getById(unit.getId()).getAssignedResponders().size());
    }

    @Test(expected = InvalidUnitException.class)
    public void changingRespondersIsRefusedWhenTheUnitIsOneOfSeveralOnAnOpenIncident() {
        UnitService unitService = busyRuleService();
        Unit first = addUnitWithResponders(unitService, "Alpha", 50);
        Unit second = addUnitWithResponders(unitService, "Bravo", 60);
        Incident incident = new Incident(0, "Title", "Desc", "Location",
                IncidentStatus.IN_PROGRESS, IncidentType.FIRE, IncidentPriority.HIGH);
        incident.addAssignedUnit(first.getId());
        incident.addAssignedUnit(second.getId());
        incidentRepo.add(incident);

        Unit edited = unitService.getById(second.getId());
        edited.addAssignedResponder(61);
        unitService.update(edited);
    }
    /**
     * Helper method that instantiates a UnitService class
     * @return instance of UnitService
     */
    private UnitService initService(){
        return new UnitService(new StubUnitRepository());
    }

    /**
     * Builds a UnitService that can see incidents (the busy-unit rule is active).
     * Sets incidentRepo so tests can put incidents on units.
     */
    private UnitService busyRuleService() {
        incidentRepo = new StubIncidentRepository();
        Clock clock = Clock.fixed(Instant.parse("2026-11-14T15:00:00Z"), ZoneOffset.UTC);
        return new UnitService(new StubUnitRepository(), new IncidentService(incidentRepo, clock));
    }
    /** Adds a fire unit with the given responders (ids chosen to avoid the stub's seed responders). */
    private Unit addUnitWithResponders(UnitService unitService, String name, int... responderIds) {
        Unit unit = new Unit(0, name, IncidentType.FIRE, "Sector 1");
        for (int id : responderIds) unit.addAssignedResponder(id);
        return unitService.add(unit);
    }
    /** Stores an incident with the given status that holds the given unit. */
    private Incident putIncidentOnUnit(Unit unit, IncidentStatus status) {
        Incident incident = new Incident(0, "Title", "Desc", "Location",
                status, IncidentType.FIRE, IncidentPriority.HIGH);
        incident.addAssignedUnit(unit.getId());
        return incidentRepo.add(incident);
    }
}