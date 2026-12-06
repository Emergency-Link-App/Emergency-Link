package com.example.emergencylink.integration.business.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;



import androidx.test.core.app.ApplicationProvider;

import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.Exceptions.InvalidUnitException;
import com.example.emergencylink.Exceptions.UnitDoesNotExistException;
import com.example.emergencylink.business.services.UnitService;
import com.example.emergencylink.objects.CallStatus;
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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;


public class UnitServiceIntegrationTest {
    private static class TestableUnitService extends UnitService {
        TestableUnitService(UnitRegistrationRepository repo) {
            super(repo);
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
        Unit unit = new Unit(0, name, type, location, CallStatus.Available);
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
        service.updateUnit(new Unit(9999, "Ghost", IncidentType.FIRE, "Nowhere", CallStatus.Available));
    }

    @Test(expected = InvalidIdException.class)
    public void testUpdatingUnitWithInvalidIdThrows() {
        service.updateUnit(new Unit(0, "Ghost", IncidentType.FIRE, "Nowhere", CallStatus.Available));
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

    // ---------- responders cannot change while the unit is responding ----------

    @Test
    public void testResponderChangeRefusedWhileUnitIsResponding() {
        setCallStatus(patrol, CallStatus.Responding);       // patrol has responders 12 and 13

        Unit edited = service.getById(patrol.getId());
        edited.addAssignedResponder(14);

        try {
            service.updateUnit(edited);
            fail("Expected the responder change to be refused");
        } catch (InvalidUnitException expected) {
            // refused
        }
        assertEquals(Arrays.asList(12, 13), service.getById(patrol.getId()).getAssignedResponders());
    }

    @Test
    public void testRenameAllowedWhileUnitIsResponding() {
        setCallStatus(patrol, CallStatus.Responding);

        Unit edited = service.getById(patrol.getId());
        edited.setUnitName("Patrol 3 (renamed)");
        service.updateUnit(edited);

        assertEquals("Patrol 3 (renamed)", service.getById(patrol.getId()).getUnitName());
    }

    @Test
    public void testResponderChangeAllowedOnceUnitIsAvailableAgain() {
        setCallStatus(patrol, CallStatus.Responding);
        setCallStatus(patrol, CallStatus.Available);

        Unit edited = service.getById(patrol.getId());
        edited.addAssignedResponder(14);
        service.updateUnit(edited);

        assertEquals(Arrays.asList(12, 13, 14), service.getById(patrol.getId()).getAssignedResponders());
    }

    @Test
    public void testCallStatusIsSaved() {
        setCallStatus(medic, CallStatus.Unavailable);

        assertEquals(CallStatus.Unavailable, service.getById(medic.getId()).getCallStatus());
    }

    /** Saves a new call status on the stored unit without changing its responders. */
    private void setCallStatus(Unit unit, CallStatus status) {
        Unit edited = service.getById(unit.getId());
        edited.setCallStatus(status);
        service.updateUnit(edited);
    }

    // ---------- deleting (soft) ----------

    @Test
    public void testDeletedUnitIsHiddenFromLists() {
        service.delete(medic.getId());

        assertEquals(Arrays.asList("Engine 1", "Patrol 3"), unitNames());
        for (Unit unit : service.find(IncidentType.EMT)) {
            assertTrue(unit.getId() != medic.getId());
        }
    }

    @Test
    public void testDeletedUnitIsStillStoredAndFlagged() {
        service.delete(patrol.getId());                    // patrol has responders 12 and 13

        Unit loaded = service.getById(patrol.getId());
        assertNotNull(loaded);
        assertTrue(loaded.isDeleted());
        assertEquals("Patrol 3", loaded.getUnitName());
        assertTrue(loaded.getAssignedResponders().isEmpty());
    }

    @Test
    public void testDeletingOneUnitDoesNotChangeOthers() {
        service.delete(engine.getId());

        Unit loaded = service.getById(patrol.getId());
        assertFalse(loaded.isDeleted());
        assertEquals("Patrol 3", loaded.getUnitName());
        assertEquals(Arrays.asList(12, 13), loaded.getAssignedResponders());
        assertEquals("Medic 2", service.getById(medic.getId()).getUnitName());
    }

    @Test
    public void testDeletedUnitsRespondersAreFreed() {
        service.delete(patrol.getId());

        assertNull(service.findByResponder(12));
        Unit saved = service.addUnit(newUnit("Patrol 4", IncidentType.POLICE, "Uptown", 12, 13));
        assertEquals(Arrays.asList(12, 13), service.getById(saved.getId()).getAssignedResponders());
    }

    @Test
    public void testDeletingUnitOnAResolvedIncidentKeepsTheIncident() {
        SQLIncidentRepository incidentRepo = new SQLIncidentRepository(dbHelper);
        Incident incident = new Incident(0, "Title", "Desc", "Location",
                IncidentStatus.RESOLVED, IncidentType.FIRE, IncidentPriority.HIGH);
        incident.addAssignedUnit(engine.getId());
        Incident saved = incidentRepo.add(incident);

        service.delete(engine.getId());                    // a hard delete would break the foreign key

        assertEquals(Arrays.asList(engine.getId()), incidentRepo.getById(saved.getId()).getAssignedUnits());
        assertEquals("Engine 1", service.getById(engine.getId()).getUnitName());
    }

    @Test
    public void testDeletingUnavailableUnitIsAllowed() {
        setCallStatus(medic, CallStatus.Unavailable);

        service.delete(medic.getId());

        assertTrue(service.getById(medic.getId()).isDeleted());
    }

    @Test
    public void testDeletingRespondingUnitIsRefused() {
        setCallStatus(engine, CallStatus.Responding);

        try {
            service.delete(engine.getId());
            fail("Expected deleting a responding unit to be refused");
        } catch (InvalidUnitException expected) {
            // refused
        }

        Unit loaded = service.getById(engine.getId());
        assertFalse(loaded.isDeleted());
        assertEquals(Arrays.asList(11), loaded.getAssignedResponders());
        assertEquals(3, service.getAll().size());
    }

    @Test(expected = UnitDoesNotExistException.class)
    public void testDeletingUnknownUnitThrows() {
        service.delete(9999);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDeletingAUnitTwiceThrows() {
        service.delete(medic.getId());
        service.delete(medic.getId());
    }

    @Test
    public void testUpdatingADeletedUnitIsRefused() {
        service.delete(medic.getId());
        Unit edited = service.getById(medic.getId());
        edited.setDeleted(false);
        edited.setUnitName("Back again");

        try {
            service.updateUnit(edited);
            fail("Expected updating a deleted unit to be refused");
        } catch (InvalidUnitException expected) {
            // refused
        }

        Unit loaded = service.getById(medic.getId());
        assertTrue(loaded.isDeleted());
        assertEquals("Medic 2", loaded.getUnitName());
    }
}
