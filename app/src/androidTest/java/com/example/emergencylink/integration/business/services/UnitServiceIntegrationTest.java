package com.example.emergencylink.integration.business.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;



import androidx.test.core.app.ApplicationProvider;

import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.Exceptions.InvalidUnitException;
import com.example.emergencylink.Exceptions.UnitDoesNotExistException;
import com.example.emergencylink.business.services.IncidentService;
import com.example.emergencylink.business.services.UnitService;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.Unit;

import com.example.emergencylink.persistence.interfaces.UnitRegistrationRepository;
import com.example.emergencylink.persistence.real.AppDatabaseHelper;
import com.example.emergencylink.persistence.real.SQLIncidentRepository;
import com.example.emergencylink.persistence.real.SQLUnitRegistrationRepository;

import org.junit.After;
import org.junit.Before;

import org.junit.Test;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;


public class UnitServiceIntegrationTest {
    private static class TestableUnitService extends UnitService {
        TestableUnitService(UnitRegistrationRepository repo) {
            super(repo);
        }
        TestableUnitService(UnitRegistrationRepository repo, IncidentService incidentService) {
            super(repo, incidentService);
        }

        Unit addUnit(Unit unit) {
            return add(unit);
        }

        void updateUnit(Unit unit) {
            update(unit);
        }
    }
    //Leave this null to use-in memory DB.
    private static final String TEST_DB = null;
    private TestableUnitService service;
    private Unit engine;
    private Unit medic;
    private Unit patrol;
    private AppDatabaseHelper dbHelper;
    private SQLIncidentRepository incidentRepo;

    @Before
    public void setUp() {
        dbHelper = new AppDatabaseHelper(ApplicationProvider.getApplicationContext(),TEST_DB);
        service = new TestableUnitService(new SQLUnitRegistrationRepository(dbHelper));

        engine = service.addUnit(newUnit("Engine 1", IncidentType.FIRE, "Station 1", 11));
        medic = service.addUnit(newUnit("Medic 2", IncidentType.EMT, "Station 2"));
        patrol = service.addUnit(newUnit("Patrol 3", IncidentType.POLICE, "Downtown", 12, 13));
    }

    @After
    public void tearDown(){
        if(dbHelper!=null){
            dbHelper.close();
        }
    }

    // ---------- helpers ----------

    private Unit newUnit(String name, IncidentType type, String location, int... responderIds) {
        Unit unit = new Unit(0, name, type, location);
        for (int id : responderIds) {
            unit.addAssignedResponder(id);
        }
        return unit;
    }

    // Sorted names, so assertions don't depend on storage order.
    private ArrayList<String> unitNames() {
        ArrayList<String> names = new ArrayList<>();
        for (Unit unit : service.getAll()) {
            names.add(unit.getUnitName());
        }
        Collections.sort(names);
        return names;
    }

    // ---------- adding and reading ----------

    @Test
    public void testAddedUnitGetsAnId() {
        Unit saved = service.addUnit(newUnit("Engine 9", IncidentType.FIRE, "Station 9"));

        assertTrue(saved.getId() > 0);
    }

    @Test
    public void testEachUnitGetsADifferentId() {
        assertTrue(engine.getId() != medic.getId());
        assertTrue(medic.getId() != patrol.getId());
        assertTrue(engine.getId() != patrol.getId());
    }

    @Test
    public void testAddedUnitIsSavedWithAllFields() {
        Unit saved = service.addUnit(newUnit("Engine 9", IncidentType.FIRE, "Station 9", 21, 22));

        Unit loaded = service.getById(saved.getId());

        assertEquals("Engine 9", loaded.getUnitName());
        assertEquals(IncidentType.FIRE, loaded.getUnitType());
        assertEquals("Station 9", loaded.getAssignedLocation());
        assertEquals(Arrays.asList(21, 22), loaded.getAssignedResponders());
    }

    @Test
    public void testUnitWithoutRespondersHasEmptyList() {
        assertTrue(service.getById(medic.getId()).getAssignedResponders().isEmpty());
    }

    @Test
    public void testGetAllReturnsEveryUnit() {
        assertEquals(Arrays.asList("Engine 1", "Medic 2", "Patrol 3"), unitNames());
    }

    @Test
    public void testGetByIdReturnsNullForUnknownUnit() {
        assertNull(service.getById(9999));
    }

    @Test(expected = InvalidIdException.class)
    public void testGetByIdWithInvalidIdThrows() {
        service.getById(0);
    }

    // ---------- validation on add ----------

    @Test(expected = IllegalArgumentException.class)
    public void testAddingNullUnitThrows() {
        service.addUnit(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddingUnitThatAlreadyHasAnIdThrows() {
        Unit unit = newUnit("Engine 9", IncidentType.FIRE, "Station 9");
        unit.setId(5);

        service.addUnit(unit);
    }

    @Test(expected = InvalidUnitException.class)
    public void testAddingUnitWithBlankNameIsRejected() {
        service.addUnit(newUnit("", IncidentType.FIRE, "Station 9"));
    }

    @Test(expected = InvalidUnitException.class)
    public void testAddingUnitWithWhitespaceNameIsRejected() {
        service.addUnit(newUnit("   ", IncidentType.FIRE, "Station 9"));
    }

    @Test(expected = InvalidUnitException.class)
    public void testAddingUnitWithNullNameIsRejected() {
        service.addUnit(newUnit(null, IncidentType.FIRE, "Station 9"));
    }

    @Test(expected = InvalidUnitException.class)
    public void testAddingUnitWithoutTypeIsRejected() {
        service.addUnit(newUnit("Engine 9", null, "Station 9"));
    }

    @Test
    public void testRejectedUnitIsNotSaved() {
        try {
            service.addUnit(newUnit("", IncidentType.FIRE, "Station 9"));
            fail("Expected the blank name to be rejected");
        } catch (InvalidUnitException expected) {
            // rejected before anything is stored
        }

        assertEquals(3, service.getAll().size());
    }

    @Test
    public void testUnitWithoutALocationIsCurrentlyAccepted() {
        Unit saved = service.addUnit(newUnit("Engine 9", IncidentType.FIRE, ""));

        assertEquals("", service.getById(saved.getId()).getAssignedLocation());
    }

    // ---------- updating ----------

    @Test
    public void testUpdatedFieldsAreSaved() {
        Unit edited = service.getById(engine.getId());
        edited.setUnitName("Engine 1 (renamed)");
        edited.setUnitType(IncidentType.EMT);
        edited.setAssignedLocation("Station 10");

        service.updateUnit(edited);

        Unit loaded = service.getById(engine.getId());
        assertEquals("Engine 1 (renamed)", loaded.getUnitName());
        assertEquals(IncidentType.EMT, loaded.getUnitType());
        assertEquals("Station 10", loaded.getAssignedLocation());
    }

    @Test
    public void testUpdatedRespondersAreSaved() {
        Unit edited = service.getById(patrol.getId());   // has responders 12 and 13
        edited.removeAssignedResponder(12);
        edited.addAssignedResponder(14);

        service.updateUnit(edited);

        assertEquals(Arrays.asList(13, 14), service.getById(patrol.getId()).getAssignedResponders());
    }

    @Test
    public void testUpdatingOneUnitDoesNotChangeOthers() {
        Unit edited = service.getById(engine.getId());
        edited.setUnitName("Engine 1 (renamed)");

        service.updateUnit(edited);

        assertEquals("Medic 2", service.getById(medic.getId()).getUnitName());
        assertEquals("Patrol 3", service.getById(patrol.getId()).getUnitName());
        assertEquals(3, service.getAll().size());
    }

    @Test(expected = UnitDoesNotExistException.class)
    public void testUpdatingUnknownUnitThrows() {
        service.updateUnit(new Unit(9999, "Ghost", IncidentType.FIRE, "Nowhere"));
    }

    @Test(expected = InvalidIdException.class)
    public void testUpdatingUnitWithInvalidIdThrows() {
        service.updateUnit(new Unit(0, "Ghost", IncidentType.FIRE, "Nowhere"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUpdatingNullUnitThrows() {
        service.updateUnit(null);
    }

    @Test
    public void testRejectedUpdateLeavesStoredUnitUnchanged() {
        Unit edited = service.getById(patrol.getId());
        edited.setUnitName("");
        edited.removeAssignedResponder(12);

        try {
            service.updateUnit(edited);
            fail("Expected the blank name to be rejected");
        } catch (InvalidUnitException expected) {
            // rejected
        }

        Unit loaded = service.getById(patrol.getId());
        assertEquals("Patrol 3", loaded.getUnitName());
        assertEquals(Arrays.asList(12, 13), loaded.getAssignedResponders());
    }

    // ---------- stored data must be isolated from callers ----------

    @Test
    public void testChangingAReadUnitDoesNotChangeTheStoredUnit() {
        Unit read = service.getById(engine.getId());
        read.setUnitName("Changed without update");
        read.addAssignedResponder(99);

        Unit loaded = service.getById(engine.getId());
        assertEquals("Engine 1", loaded.getUnitName());
        assertEquals(Arrays.asList(11), loaded.getAssignedResponders());
    }


    @Test
    public void testChangingTheAddedObjectDoesNotChangeTheStoredUnit() {
        Unit original = newUnit("Engine 9", IncidentType.FIRE, "Station 9");
        Unit saved = service.addUnit(original);

        original.setUnitName("Changed afterwards");

        assertEquals("Engine 9", service.getById(saved.getId()).getUnitName());
    }

    @Test
    public void testChangingTheUpdatedObjectDoesNotChangeTheStoredUnit() {
        Unit edited = service.getById(engine.getId());
        edited.setUnitName("Engine 1 (renamed)");
        service.updateUnit(edited);

        edited.setUnitName("Changed afterwards");

        assertEquals("Engine 1 (renamed)", service.getById(engine.getId()).getUnitName());
    }

    @Test
    public void testResponderChangeRefusedWhileUnitIsOnOpenIncident() {
        TestableUnitService busyService = busyRuleService();
        putIncidentOnUnit(patrol);                          // patrol has responders 12 and 13

        Unit edited = busyService.getById(patrol.getId());
        edited.addAssignedResponder(14);

        try {
            busyService.updateUnit(edited);
            fail("Expected the responder change to be refused");
        } catch (InvalidUnitException expected) {
            // refused
        }
        assertEquals(Arrays.asList(12, 13), busyService.getById(patrol.getId()).getAssignedResponders());
    }

    @Test
    public void testRenameAllowedWhileUnitIsOnOpenIncident() {
        TestableUnitService busyService = busyRuleService();
        putIncidentOnUnit(patrol);

        Unit edited = busyService.getById(patrol.getId());
        edited.setUnitName("Patrol 3 (renamed)");
        busyService.updateUnit(edited);

        assertEquals("Patrol 3 (renamed)", busyService.getById(patrol.getId()).getUnitName());
    }

    @Test
    public void testResponderChangeAllowedAfterIncidentIsResolved() {
        TestableUnitService busyService = busyRuleService();
        Incident incident = putIncidentOnUnit(patrol);
        incident.setStatus(IncidentStatus.RESOLVED);
        incidentRepo.update(incident);

        Unit edited = busyService.getById(patrol.getId());
        edited.addAssignedResponder(14);
        busyService.updateUnit(edited);

        assertEquals(Arrays.asList(12, 13, 14), busyService.getById(patrol.getId()).getAssignedResponders());
    }

    /** Builds a service over the same in-memory DB that can see incidents. */
    private TestableUnitService busyRuleService() {
        incidentRepo = new SQLIncidentRepository(dbHelper);
        return new TestableUnitService(new SQLUnitRegistrationRepository(dbHelper),
                new IncidentService(incidentRepo, Clock.systemUTC()));
    }

    /** Stores an unresolved incident that holds the given unit. */
    private Incident putIncidentOnUnit(Unit unit) {
        Incident incident = new Incident(0, "Title", "Desc", "Location",
                IncidentStatus.IN_PROGRESS, unit.getUnitType(), IncidentPriority.HIGH);
        incident.setAssignedUnitId(unit.getId());
        return incidentRepo.add(incident);
    }

}
