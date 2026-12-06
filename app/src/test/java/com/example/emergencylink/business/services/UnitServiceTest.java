package com.example.emergencylink.business.services;

import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.Exceptions.InvalidUnitException;
import com.example.emergencylink.Exceptions.UnitDoesNotExistException;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.Unit;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;



public class UnitServiceTest {

    private UnitRegistrationRepository mockUnitRepository;
    private UnitService mockUnitService;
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
        assertNotNull(unitService.add(new Unit(0, "Alpha Unit", IncidentType.FIRE, "Sector 4", CallStatus.Available)));
    }

    /**
     * Test if proper units can be added to persistence reliably
     */
    @Test
    public void addMultiGoodUnitTest(){
        UnitService unitService = initService();
        int numAdded = 3;
        int expected = unitService.getAll().size() + numAdded;

        unitService.add(new Unit(0, "Alpha Unit", IncidentType.FIRE, "Sector 1", CallStatus.Available));
        unitService.add(new Unit(0, "Bravo Unit", IncidentType.EMT, "Sector 2", CallStatus.Available));
        unitService.add(new Unit(0, "Charlie Unit", IncidentType.POLICE, "Sector 3", CallStatus.Available));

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

        Unit unit1 = unitService.add(new Unit(0, "Alpha Unit", IncidentType.FIRE, "Sector 1", CallStatus.Available));
        Unit unit2 = unitService.add(new Unit(0, "Bravo Unit", IncidentType.EMT, "Sector 2", CallStatus.Available));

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
        Unit unit = new Unit(1, "Alpha Unit", IncidentType.FIRE, "Sector 1", CallStatus.Available);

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
        Unit unit = new Unit(0, "", null, "", CallStatus.Available);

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
        Unit added = unitService.add(new Unit(0, "Alpha Unit", IncidentType.FIRE, "Sector 1", CallStatus.Available));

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
        Unit added = unitService.add(new Unit(0, "Alpha Unit", IncidentType.FIRE, "Sector 1", CallStatus.Available));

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
        Unit unit = new Unit(999, "Ghost Unit", IncidentType.FIRE, "Nowhere", CallStatus.Available);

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
        Unit unit = new Unit(-1, "Bad Unit", IncidentType.FIRE, "Nowhere", CallStatus.Available);

        when(mockUnitRepository.update(unit)).thenReturn(null);

        unitService.update(unit);

        verifyNoInteractions(mockUnitRepository);
    }
    @Test
    public void findByResponderReturnsTheUnitThatHasThem() {
        UnitService unitService = initService();
        Unit unit = new Unit(0, "Alpha Unit", IncidentType.FIRE, "Sector 1", CallStatus.Available);
        unit.addAssignedResponder(50);
        Unit added = unitService.add(unit);

        assertEquals(added.getId(), unitService.findByResponder(50).getId());
    }

    @Test
    public void findByResponderReturnsNullWhenInNoUnit() {
        assertNull(initService().findByResponder(9999));
    }
    // ---------- responders cannot change while the unit is responding ----------

    @Test(expected = InvalidUnitException.class)
    public void changingRespondersIsRefusedWhileUnitIsResponding() {
        UnitService unitService = initService();
        Unit unit = addUnitWithResponders(unitService, "Alpha", 50, 51);
        setCallStatus(unitService, unit, CallStatus.Responding);

        Unit edited = unitService.getById(unit.getId());
        edited.addAssignedResponder(52);
        unitService.update(edited);
    }

    @Test
    public void removingAResponderIsRefusedAndMessageSaysUnitIsResponding() {
        UnitService unitService = initService();
        Unit unit = addUnitWithResponders(unitService, "Alpha", 50, 51);
        setCallStatus(unitService, unit, CallStatus.Responding);

        Unit edited = unitService.getById(unit.getId());
        edited.removeAssignedResponder(51);
        try {
            unitService.update(edited);
            fail("Expected the responder change to be refused");
        } catch (InvalidUnitException e) {
            assertTrue(e.getMessage().contains("responding"));
        }
    }

    @Test
    public void refusedChangeLeavesStoredRespondersUnchanged() {
        UnitService unitService = initService();
        Unit unit = addUnitWithResponders(unitService, "Alpha", 50, 51);
        setCallStatus(unitService, unit, CallStatus.Responding);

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
    public void renamingIsAllowedWhileUnitIsResponding() {
        UnitService unitService = initService();
        Unit unit = addUnitWithResponders(unitService, "Alpha", 50, 51);
        setCallStatus(unitService, unit, CallStatus.Responding);

        Unit edited = unitService.getById(unit.getId());
        edited.setUnitName("Alpha (renamed)");
        edited.setAssignedLocation("Sector 9");
        unitService.update(edited);

        Unit loaded = unitService.getById(unit.getId());
        assertEquals("Alpha (renamed)", loaded.getUnitName());
        assertEquals("Sector 9", loaded.getAssignedLocation());
    }

    @Test
    public void changingRespondersIsAllowedOnceUnitIsAvailableAgain() {
        UnitService unitService = initService();
        Unit unit = addUnitWithResponders(unitService, "Alpha", 50, 51);
        setCallStatus(unitService, unit, CallStatus.Responding);
        setCallStatus(unitService, unit, CallStatus.Available);

        Unit edited = unitService.getById(unit.getId());
        edited.addAssignedResponder(52);
        unitService.update(edited);

        assertEquals(3, unitService.getById(unit.getId()).getAssignedResponders().size());
    }

    @Test
    public void changingRespondersIsAllowedWhileUnitIsUnavailable() {
        UnitService unitService = initService();
        Unit unit = addUnitWithResponders(unitService, "Alpha", 50, 51);
        setCallStatus(unitService, unit, CallStatus.Unavailable);

        Unit edited = unitService.getById(unit.getId());
        edited.addAssignedResponder(52);
        unitService.update(edited);

        assertEquals(3, unitService.getById(unit.getId()).getAssignedResponders().size());
    }

    @Test
    public void changingRespondersIsAllowedWhenUnitIsAvailable() {
        UnitService unitService = initService();
        Unit unit = addUnitWithResponders(unitService, "Alpha", 50, 51);

        Unit edited = unitService.getById(unit.getId());
        edited.addAssignedResponder(52);
        unitService.update(edited);

        assertEquals(3, unitService.getById(unit.getId()).getAssignedResponders().size());
    }

    @Test
    public void anotherRespondingUnitDoesNotBlockTheChange() {
        UnitService unitService = initService();
        Unit busy = addUnitWithResponders(unitService, "Busy", 50);
        Unit free = addUnitWithResponders(unitService, "Free", 60);
        setCallStatus(unitService, busy, CallStatus.Responding);

        Unit edited = unitService.getById(free.getId());
        edited.addAssignedResponder(61);
        unitService.update(edited);

        assertEquals(2, unitService.getById(free.getId()).getAssignedResponders().size());
    }

    // ---------- delete (soft) ----------

    @Test
    public void deleteAvailableUnitIsSavedAsDeletedWithoutResponders() {
        Unit unit = new Unit(5, "Alpha", IncidentType.FIRE, "Sector 1", CallStatus.Available);
        unit.addAssignedResponder(50);
        when(mockUnitRepository.getById(5)).thenReturn(unit);

        mockUnitService.delete(5);

        verify(mockUnitRepository).update(argThat(u ->
                u.getId() == 5 && u.isDeleted() && u.getAssignedResponders().isEmpty()));
    }

    @Test
    public void deleteUnavailableUnitIsAllowed() {
        Unit unit = new Unit(5, "Alpha", IncidentType.FIRE, "Sector 1", CallStatus.Unavailable);
        when(mockUnitRepository.getById(5)).thenReturn(unit);

        mockUnitService.delete(5);

        verify(mockUnitRepository).update(argThat(Unit::isDeleted));
    }

    @Test
    public void deleteRespondingUnitIsRefused() {
        Unit unit = new Unit(5, "Alpha", IncidentType.FIRE, "Sector 1", CallStatus.Responding);
        when(mockUnitRepository.getById(5)).thenReturn(unit);

        try {
            mockUnitService.delete(5);
            fail("Expected deleting a responding unit to be refused");
        } catch (InvalidUnitException expected) {
            // refused
        }

        verify(mockUnitRepository, never()).update(any());
    }

    @Test
    public void deleteUnknownUnitThrows() {
        when(mockUnitRepository.getById(999)).thenReturn(null);

        try {
            mockUnitService.delete(999);
            fail("Expected deleting an unknown unit to throw");
        } catch (UnitDoesNotExistException expected) {
            // refused
        }

        verify(mockUnitRepository, never()).update(any());
    }

    @Test(expected = InvalidIdException.class)
    public void deleteWithInvalidIdThrows() {
        mockUnitService.delete(0);
    }

    @Test
    public void deletedUnitIsHiddenFromLists() {
        UnitService unitService = initService();
        Unit keep = addUnitWithResponders(unitService, "Keep", 50);
        Unit remove = addUnitWithResponders(unitService, "Remove", 60);
        int sizeBefore = unitService.getAll().size();

        unitService.delete(remove.getId());

        assertEquals(sizeBefore - 1, unitService.getAll().size());
        for (Unit unit : unitService.find(IncidentType.FIRE)) {
            assertNotEquals(remove.getId(), unit.getId());
        }
        assertNull(unitService.findByResponder(60));
        assertNotNull(unitService.getById(keep.getId()));
    }

    @Test
    public void deletedUnitCanStillBeReadById() {
        UnitService unitService = initService();
        Unit remove = addUnitWithResponders(unitService, "Remove", 60);

        unitService.delete(remove.getId());

        Unit loaded = unitService.getById(remove.getId());
        assertNotNull(loaded);
        assertTrue(loaded.isDeleted());
        assertEquals("Remove", loaded.getUnitName());
        assertTrue(loaded.getAssignedResponders().isEmpty());
    }

    @Test
    public void deletedUnitsRespondersCanJoinAnotherUnit() {
        UnitService unitService = initService();
        Unit removed = addUnitWithResponders(unitService, "Remove", 60);

        unitService.delete(removed.getId());

        Unit added = addUnitWithResponders(unitService, "New", 60);   // would throw if 60 were still taken
        assertEquals(added.getId(), unitService.findByResponder(60).getId());
    }

    @Test(expected = IllegalArgumentException.class)
    public void deletingAUnitTwiceThrows() {
        UnitService unitService = initService();
        Unit unit = addUnitWithResponders(unitService, "Remove", 60);

        unitService.delete(unit.getId());
        unitService.delete(unit.getId());
    }

    @Test
    public void updatingADeletedUnitIsRefused() {
        UnitService unitService = initService();
        Unit unit = addUnitWithResponders(unitService, "Remove", 60);
        unitService.delete(unit.getId());

        Unit edited = unitService.getById(unit.getId());
        edited.setDeleted(false);                 // trying to undelete through update
        edited.setUnitName("Back again");
        try {
            unitService.update(edited);
            fail("Expected updating a deleted unit to be refused");
        } catch (InvalidUnitException expected) {
            // refused
        }

        Unit loaded = unitService.getById(unit.getId());
        assertTrue(loaded.isDeleted());
        assertEquals("Remove", loaded.getUnitName());
    }

    /**
     * Helper method that instantiates a UnitService class
     * @return instance of UnitService
     */
    private UnitService initService(){
        return new UnitService(new StubUnitRepository());
    }

    /** Adds a fire unit with the given responders (ids chosen to avoid the stub's seed responders). */
    private Unit addUnitWithResponders(UnitService unitService, String name, int... responderIds) {
        Unit unit = new Unit(0, name, IncidentType.FIRE, "Sector 1", CallStatus.Available);
        for (int id : responderIds) unit.addAssignedResponder(id);
        return unitService.add(unit);
    }
    /** Saves a new call status on the stored unit without changing its responders. */
    private void setCallStatus(UnitService unitService, Unit unit, CallStatus status) {
        Unit edited = unitService.getById(unit.getId());
        edited.setCallStatus(status);
        unitService.update(edited);
    }
}