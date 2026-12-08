package com.example.emergencylink.business.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.emergencylink.Exceptions.FirstResponderUnavailableException;
import com.example.emergencylink.Exceptions.IncidentDoesNotExistException;
import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.Exceptions.UnitDoesNotExistException;
import com.example.emergencylink.business.util.FakeHasher;
import com.example.emergencylink.business.util.ResponseTimeEstimator;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.persistence.fake.StubCredentialRepository;
import com.example.emergencylink.persistence.fake.StubHistoryRepo;
import com.example.emergencylink.persistence.fake.StubIncidentRepository;
import com.example.emergencylink.persistence.fake.StubUnitRepository;
import com.example.emergencylink.persistence.fake.StubUserRepository;

import org.junit.Before;
import org.junit.Test;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

public class DispatchServiceTest {
    private DispatchService dispatchService;
    private IncidentService incidentService;
    private UserService userService;
    private UnitService unitService;
    private StubUnitRepository unitRepo;
    private SessionToken sessionToken;
    private IncidentQueueService mockIncidentQueueService;

    @Before
    public void setUp() {
        Clock clock = mock(Clock.class);
        when(clock.instant()).thenReturn(Instant.parse("2026-01-01T00:00:00Z"));
        userService = new UserService(new StubUserRepository(), new FakeHasher(), new StubCredentialRepository());
        incidentService = new IncidentService(new StubIncidentRepository(), clock);
        unitRepo = new StubUnitRepository();
        unitService = new UnitService(unitRepo);

        //Mocking IncidentQueueService and nextFor so we don't need to test queue service in here.
        this.mockIncidentQueueService = mock(IncidentQueueService.class);
        when(mockIncidentQueueService.nextFor(any(IncidentType.class), anyInt())).thenReturn(null);
        dispatchService = new DispatchService(incidentService, userService, unitService,
                new HistoryService(new StubHistoryRepo()),mockIncidentQueueService);
        sessionToken = new SessionToken(1, "TimAllen", "Allen", "Tim", UserType.Dispatcher);
    }

    // ---------- helpers (they use their own data, not the stubs' seed data) ----------

    private User addResponder(String name, CallStatus status) {
        return userService.add(User.FirstResponder(name, "Test", name.toLowerCase() + "_unit",
                status, IncidentType.FIRE));
    }

    private Unit addUnit(String name, IncidentType type, User... members) {
        Unit unit = new Unit(0, name, type, "Station", CallStatus.Available);
        for (User member : members) unit.addAssignedResponder(member.getId());
        return unitService.add(unit);
    }

    /** Builds an unsaved fire incident holding the given units; NO_UNIT means "no unit". */
    private Incident newIncident(String title, int... unitIds) {
        Incident incident = new Incident(title, "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);
        for (int unitId : unitIds) {
            if (unitId != Incident.NO_UNIT) incident.addAssignedUnit(unitId);
        }
        return incident;
    }
    /** An edited copy of an incident (same id) holding exactly the given units; NO_UNIT means none. */
    private Incident edited(Incident original, IncidentStatus status, int... unitIds) {
        Incident copy = new Incident(original.getId(), original.getTitle(), original.getDescription(),
                original.getLocation(), status, original.getType(), original.getPriority());
        for (int unitId : unitIds) {
            if (unitId != Incident.NO_UNIT) copy.addAssignedUnit(unitId);
        }
        return copy;
    }
    /** The unit ids stored for an incident. */
    private List<Integer> unitsOf(Incident incident) {
        return incidentService.getById(incident.getId()).getAssignedUnits();
    }

    private CallStatus statusOf(User user) {
        return userService.getById(user.getId()).getCallStatus();
    }

    // ---------- createIncident ----------

    @Test
    public void createWithUnitMarksEveryMemberResponding() {
        User ann = addResponder("Ann", CallStatus.Available);
        User ben = addResponder("Ben", CallStatus.Available);
        Unit engine = addUnit("Engine 1", IncidentType.FIRE, ann, ben);

        Incident created = dispatchService.createIncident(newIncident("Fire", engine.getId()), sessionToken);

        assertEquals(List.of(engine.getId()), unitsOf(created));
        assertEquals(CallStatus.Responding, statusOf(ann));
        assertEquals(CallStatus.Responding, statusOf(ben));
    }

    @Test
    public void createWithoutUnitChangesNoResponderStatus() {
        User ann = addResponder("Ann", CallStatus.Available);
        addUnit("Engine 1", IncidentType.FIRE, ann);

        dispatchService.createIncident(newIncident("Fire", Incident.NO_UNIT), sessionToken);

        assertEquals(CallStatus.Available, statusOf(ann));
    }

    @Test
    public void createWithAUnitHeldByAnOpenIncidentIsRejected() {
        User ann = addResponder("Ann", CallStatus.Available);
        Unit engine = addUnit("Engine 1", IncidentType.FIRE, ann);
        dispatchService.createIncident(newIncident("First fire", engine.getId()), sessionToken);
        int before = incidentService.getAll().size();

        assertThrows(FirstResponderUnavailableException.class,
                () -> dispatchService.createIncident(newIncident("Second fire", engine.getId()), sessionToken));
        assertEquals(before, incidentService.getAll().size());   // nothing was saved
    }

    @Test
    public void storedCallStatusDoesNotDecideAvailability() {
        // Only incidents make a unit busy; a responder's stored status is display only.
        User off = addResponder("Off", CallStatus.Unavailable);
        Unit engine = addUnit("Engine 1", IncidentType.FIRE, off);

        Incident created = dispatchService.createIncident(newIncident("Fire", engine.getId()), sessionToken);

        assertEquals(List.of(engine.getId()), unitsOf(created));
    }

    @Test
    public void createWithAUnitThatHasNoRespondersIsRejected() {
        Unit empty = addUnit("Empty", IncidentType.FIRE);

        assertThrows(FirstResponderUnavailableException.class,
                () -> dispatchService.createIncident(newIncident("Fire", empty.getId()), sessionToken));
    }

    @Test
    public void createWithUnknownUnitIsRejected() {
        assertThrows(UnitDoesNotExistException.class,
                () -> dispatchService.createIncident(newIncident("Fire", 9999), sessionToken));
    }

    @Test
    public void createWithAUnitOfTheWrongTypeIsRejected() {
        User ann = addResponder("Ann", CallStatus.Available);
        Unit medic = addUnit("Medic 1", IncidentType.EMT, ann);

        assertThrows(InvalidIncidentException.class,
                () -> dispatchService.createIncident(newIncident("Fire", medic.getId()), sessionToken));
        assertEquals(CallStatus.Available, statusOf(ann));
    }

    @Test
    public void invalidCreateDoesNotChangeResponderStatus() {
        User ann = addResponder("Ann", CallStatus.Available);
        Unit engine = addUnit("Engine 1", IncidentType.FIRE, ann);

        assertThrows(InvalidIncidentException.class,
                () -> dispatchService.createIncident(newIncident("", engine.getId()), sessionToken));   // blank title
        assertEquals(CallStatus.Available, statusOf(ann));
    }

    @Test(expected = IllegalArgumentException.class)
    public void createWithNullIncidentThrows() {
        dispatchService.createIncident(null, sessionToken);
    }

    @Test(expected = InvalidIncidentException.class)
    public void createWithNullStatusIsRejected() {
        dispatchService.createIncident(new Incident("Title", "Description", "Location",
                null, IncidentType.FIRE, IncidentPriority.LOW), sessionToken);
    }

    @Test(expected = InvalidIncidentException.class)
    public void createAsResolvedIsRejected() {
        dispatchService.createIncident(new Incident("Title", "Description", "Location",
                IncidentStatus.RESOLVED, IncidentType.FIRE, IncidentPriority.LOW), sessionToken);
    }

    @Test
    public void createIncidentRecordsHistoryForAddedIncident() {
        IncidentService incidentMock = mock(IncidentService.class);
        HistoryService historyMock = mock(HistoryService.class);
        IncidentQueueService mockIncidentQueueService = mock(IncidentQueueService.class);
        DispatchService dispatch = new DispatchService(incidentMock, userService, unitService, historyMock,mockIncidentQueueService);
        Incident input = new Incident(0, "T", "D", "L", IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW);
        Incident saved = new Incident(5, "T", "D", "L", IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW);
        when(incidentMock.add(input)).thenReturn(saved);
        when(mockIncidentQueueService.nextFor(any(IncidentType.class), anyInt())).thenReturn(null);
        Incident result = dispatch.createIncident(input, sessionToken);

        assertSame(saved, result);
        verify(historyMock).recordCreate(saved, sessionToken);
    }

    // ---------- updateIncident ----------

    @Test
    public void assigningAUnitOnUpdateIsSavedAndMarksMembersResponding() {
        User ann = addResponder("Ann", CallStatus.Available);
        Unit engine = addUnit("Engine 1", IncidentType.FIRE, ann);
        Incident created = dispatchService.createIncident(newIncident("Fire", Incident.NO_UNIT), sessionToken);

        dispatchService.updateIncident(edited(created, IncidentStatus.NEW, engine.getId()), sessionToken);

        assertEquals(List.of(engine.getId()), unitsOf(created));
        assertEquals(CallStatus.Responding, statusOf(ann));
    }

    @Test
    public void removingTheUnitFreesItsMembers() {
        User ann = addResponder("Ann", CallStatus.Available);
        Unit engine = addUnit("Engine 1", IncidentType.FIRE, ann);
        Incident created = dispatchService.createIncident(newIncident("Fire", engine.getId()), sessionToken);

        dispatchService.updateIncident(edited(created, IncidentStatus.NEW, Incident.NO_UNIT), sessionToken);

        assertTrue(unitsOf(created).isEmpty());
        assertEquals(CallStatus.Available, statusOf(ann));
    }

    @Test
    public void swappingUnitsUpdatesBothUnitsMembers() {
        User ann = addResponder("Ann", CallStatus.Available);
        User ben = addResponder("Ben", CallStatus.Available);
        Unit first = addUnit("Engine 1", IncidentType.FIRE, ann);
        Unit second = addUnit("Engine 2", IncidentType.FIRE, ben);
        Incident created = dispatchService.createIncident(newIncident("Fire", first.getId()), sessionToken);

        dispatchService.updateIncident(edited(created, IncidentStatus.NEW, second.getId()), sessionToken);

        assertEquals(CallStatus.Available, statusOf(ann));
        assertEquals(CallStatus.Responding, statusOf(ben));
    }

    @Test
    public void resolvingTheIncidentFreesItsUnit() {
        User ann = addResponder("Ann", CallStatus.Available);
        Unit engine = addUnit("Engine 1", IncidentType.FIRE, ann);
        Incident created = dispatchService.createIncident(newIncident("Fire", engine.getId()), sessionToken);

        dispatchService.updateIncident(edited(created, IncidentStatus.RESOLVED, engine.getId()), sessionToken);

        assertEquals(CallStatus.Available, statusOf(ann));
    }

    @Test
    public void reopeningTheIncidentTakesTheUnitAgain() {
        User ann = addResponder("Ann", CallStatus.Available);
        Unit engine = addUnit("Engine 1", IncidentType.FIRE, ann);
        Incident created = dispatchService.createIncident(newIncident("Fire", engine.getId()), sessionToken);
        dispatchService.updateIncident(edited(created, IncidentStatus.RESOLVED, engine.getId()), sessionToken);

        dispatchService.updateIncident(edited(created, IncidentStatus.IN_PROGRESS, engine.getId()), sessionToken);

        assertEquals(CallStatus.Responding, statusOf(ann));
    }

    @Test
    public void reopeningFailsWhenTheUnitIsBusyElsewhere() {
        User ann = addResponder("Ann", CallStatus.Available);
        Unit engine = addUnit("Engine 1", IncidentType.FIRE, ann);
        Incident first = dispatchService.createIncident(newIncident("First fire", engine.getId()), sessionToken);
        dispatchService.updateIncident(edited(first, IncidentStatus.RESOLVED, engine.getId()), sessionToken);
        dispatchService.createIncident(newIncident("Second fire", engine.getId()), sessionToken);   // unit is busy again

        assertThrows(FirstResponderUnavailableException.class, () ->
                dispatchService.updateIncident(edited(first, IncidentStatus.IN_PROGRESS, engine.getId()), sessionToken));
    }

    @Test
    public void editingAnIncidentKeepsItsUnit() {
        User ann = addResponder("Ann", CallStatus.Available);
        Unit engine = addUnit("Engine 1", IncidentType.FIRE, ann);
        Incident created = dispatchService.createIncident(newIncident("Fire", engine.getId()), sessionToken);

        // The unit's members are Responding, but the unit is already on this incident.
        dispatchService.updateIncident(edited(created, IncidentStatus.IN_PROGRESS, engine.getId()), sessionToken);

        assertEquals(List.of(engine.getId()), unitsOf(created));
        assertEquals(CallStatus.Responding, statusOf(ann));
    }

    @Test
    public void addingABusyUnitOnUpdateIsRejected() {
        User ann = addResponder("Ann", CallStatus.Available);
        Unit engine = addUnit("Engine 1", IncidentType.FIRE, ann);
        dispatchService.createIncident(newIncident("First fire", engine.getId()), sessionToken);
        Incident second = dispatchService.createIncident(newIncident("Second fire", Incident.NO_UNIT), sessionToken);

        assertThrows(FirstResponderUnavailableException.class, () ->
                dispatchService.updateIncident(edited(second, IncidentStatus.NEW, engine.getId()), sessionToken));
        assertTrue(unitsOf(second).isEmpty());
    }

    @Test
    public void rejectedUpdateChangesNoResponderStatus() {
        User ann = addResponder("Ann", CallStatus.Available);
        User ben = addResponder("Ben", CallStatus.Available);
        Unit assigned = addUnit("Engine 1", IncidentType.FIRE, ann);
        Unit newcomer = addUnit("Engine 2", IncidentType.FIRE, ben);
        Incident created = dispatchService.createIncident(newIncident("Fire", assigned.getId()), sessionToken);

        // Swap units, but with a blank title so the save is rejected.
        Incident invalid = new Incident(created.getId(), "", "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);
        invalid.addAssignedUnit(newcomer.getId());

        assertThrows(InvalidIncidentException.class, () -> dispatchService.updateIncident(invalid, sessionToken));

        assertEquals(CallStatus.Responding, statusOf(ann));   // not freed
        assertEquals(CallStatus.Available, statusOf(ben));    // not taken
        assertEquals(List.of(assigned.getId()), unitsOf(created));
    }

    @Test
    public void listingAUnitOnAResolvedIncidentDoesNotMakeItsMembersBusy() {
        User ann = addResponder("Ann", CallStatus.Available);
        Unit engine = addUnit("Engine 1", IncidentType.FIRE, ann);
        Incident created = dispatchService.createIncident(newIncident("Fire", Incident.NO_UNIT), sessionToken);

        dispatchService.updateIncident(edited(created, IncidentStatus.RESOLVED, engine.getId()), sessionToken);

        assertEquals(CallStatus.Available, statusOf(ann));   // a resolved incident holds nobody
    }

    @Test
    public void editingAResolvedIncidentDoesNotFreeAUnitBusyElsewhere() {
        User ann = addResponder("Ann", CallStatus.Available);
        Unit engine = addUnit("Engine 1", IncidentType.FIRE, ann);
        Incident first = dispatchService.createIncident(newIncident("First fire", engine.getId()), sessionToken);
        dispatchService.updateIncident(edited(first, IncidentStatus.RESOLVED, engine.getId()), sessionToken);
        dispatchService.createIncident(newIncident("Second fire", engine.getId()), sessionToken);   // unit busy

        dispatchService.updateIncident(edited(first, IncidentStatus.RESOLVED, engine.getId()), sessionToken);

        assertEquals(CallStatus.Responding, statusOf(ann));
    }

    @Test
    public void updateRecordsTheUnitNamesInHistory() {
        User ann = addResponder("Ann", CallStatus.Available);
        Unit engine = addUnit("Engine 1", IncidentType.FIRE, ann);
        HistoryService historyMock = mock(HistoryService.class);
        DispatchService dispatch = new DispatchService(incidentService, userService, unitService, historyMock,mockIncidentQueueService);
        Incident created = dispatch.createIncident(newIncident("Fire", Incident.NO_UNIT), sessionToken);

        dispatch.updateIncident(edited(created, IncidentStatus.NEW, engine.getId()), sessionToken);

        verify(historyMock).recordEdit(any(Incident.class), any(Incident.class), eq(sessionToken),
                eq(List.of("Engine 1")), eq(List.of()));
    }

    @Test(expected = IncidentDoesNotExistException.class)
    public void updateUnknownIncidentThrows() {
        dispatchService.updateIncident(new Incident(9999, "Ghost", "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW), sessionToken);
    }

    @Test(expected = IllegalArgumentException.class)
    public void updateWithNullIncidentThrows() {
        dispatchService.updateIncident(null, sessionToken);
    }

    @Test(expected = InvalidIdException.class)
    public void updateWithNewIncidentThrows() {
        dispatchService.updateIncident(new Incident(), sessionToken);
    }

    // ---------- deleteIncident ----------

    @Test
    public void deleteFreesTheUnitsMembers() {
        User ann = addResponder("Ann", CallStatus.Available);
        Unit engine = addUnit("Engine 1", IncidentType.FIRE, ann);
        Incident created = dispatchService.createIncident(newIncident("Fire", engine.getId()), sessionToken);

        dispatchService.deleteIncident(created.getId(), sessionToken);

        assertNull(incidentService.getById(created.getId()));
        assertEquals(CallStatus.Available, statusOf(ann));
    }

    @Test
    public void deleteResolvedIncidentIsRejected() {
        Incident created = dispatchService.createIncident(newIncident("Fire", Incident.NO_UNIT), sessionToken);
        dispatchService.updateIncident(edited(created, IncidentStatus.RESOLVED, Incident.NO_UNIT), sessionToken);

        assertThrows(IllegalStateException.class,
                () -> dispatchService.deleteIncident(created.getId(), sessionToken));
        assertEquals(IncidentStatus.RESOLVED, incidentService.getById(created.getId()).getStatus());
    }

    @Test(expected = IncidentDoesNotExistException.class)
    public void deleteUnknownIncidentThrows() {
        dispatchService.deleteIncident(9999, sessionToken);
    }

    @Test(expected = InvalidIdException.class)
    public void deleteWithInvalidIdThrows() {
        dispatchService.deleteIncident(0, sessionToken);
    }

    @Test(expected = IllegalArgumentException.class)
    public void deleteWithNullTokenThrows() {
        dispatchService.deleteIncident(1, null);
    }

    // ---------- getAvailableUnits ----------

    @Test
    public void availableUnitsExcludeBusyAndEmptyUnits() {
        User free = addResponder("Free", CallStatus.Available);
        User busy = addResponder("Busy", CallStatus.Available);
        Unit freeUnit = addUnit("Free unit", IncidentType.FIRE, free);
        Unit busyUnit = addUnit("Busy unit", IncidentType.FIRE, busy);
        addUnit("Empty unit", IncidentType.FIRE);
        dispatchService.createIncident(newIncident("Fire", busyUnit.getId()), sessionToken);

        List<Unit> available = dispatchService.getAvailableUnits(IncidentType.FIRE, List.of());

        assertTrue(available.stream().anyMatch(u -> u.getId() == freeUnit.getId()));
        assertTrue(available.stream().noneMatch(u -> u.getUnitName().equals("Busy unit")));
        assertTrue(available.stream().noneMatch(u -> u.getUnitName().equals("Empty unit")));
    }

    @Test
    public void availableUnitsOnlyIncludeTheRequestedType() {
        User ann = addResponder("Ann", CallStatus.Available);
        addUnit("Medic 1", IncidentType.EMT, ann);

        List<Unit> available = dispatchService.getAvailableUnits(IncidentType.FIRE, List.of());

        assertTrue(available.stream().noneMatch(u -> u.getUnitName().equals("Medic 1")));
    }

    @Test
    public void theUnitBeingEditedStaysSelectableEvenWhenBusy() {
        User ann = addResponder("Ann", CallStatus.Available);
        Unit engine = addUnit("Engine 1", IncidentType.FIRE, ann);
        dispatchService.createIncident(newIncident("Fire", engine.getId()), sessionToken);   // now busy

        assertTrue(dispatchService.getAvailableUnits(IncidentType.FIRE, List.of()).stream()
                .noneMatch(u -> u.getId() == engine.getId()));
        assertTrue(dispatchService.getAvailableUnits(IncidentType.FIRE, List.of(engine.getId())).stream()
                .anyMatch(u -> u.getId() == engine.getId()));
    }

    @Test
    public void deletedUnitIsNotOfferedForANewIncident() {
        User ann = addResponder("Ann", CallStatus.Available);
        Unit engine = addUnit("Engine 1", IncidentType.FIRE, ann);
        unitService.delete(engine.getId());

        assertTrue(dispatchService.getAvailableUnits(IncidentType.FIRE, List.of()).stream()
                .noneMatch(u -> u.getId() == engine.getId()));
    }

    @Test
    public void deletedUnitStaysSelectableOnTheIncidentThatHasIt() {
        User ann = addResponder("Ann", CallStatus.Available);
        Unit engine = addUnit("Engine 1", IncidentType.FIRE, ann);
        unitService.delete(engine.getId());

        assertTrue(dispatchService.getAvailableUnits(IncidentType.FIRE, List.of(engine.getId())).stream()
                .anyMatch(u -> u.getId() == engine.getId()));
        assertTrue(dispatchService.getAvailableUnits(IncidentType.EMT, List.of(engine.getId())).stream()
                .noneMatch(u -> u.getId() == engine.getId()));
    }

    @Test
    public void incidentWithADeletedUnitCanStillBeUpdated() {
        User ann = addResponder("Ann", CallStatus.Available);
        Unit engine = addUnit("Engine 1", IncidentType.FIRE, ann);
        Incident created = dispatchService.createIncident(newIncident("Fire", engine.getId()), sessionToken);
        dispatchService.updateIncident(edited(created, IncidentStatus.RESOLVED, engine.getId()), sessionToken);
        unitService.delete(engine.getId());

        Incident again = incidentService.getById(created.getId());
        again.setDescription("Report filed");
        dispatchService.updateIncident(again, sessionToken);              // no UnitDoesNotExistException

        assertEquals(List.of(engine.getId()), incidentService.getById(created.getId()).getAssignedUnits());
    }

    // ---------- findIncidentsByResponder ----------

    @Test
    public void findsTheIncidentsOfTheRespondersUnit() {
        User ann = addResponder("Ann", CallStatus.Available);
        Unit engine = addUnit("Engine 1", IncidentType.FIRE, ann);
        Incident first = dispatchService.createIncident(newIncident("First fire", engine.getId()), sessionToken);
        dispatchService.updateIncident(edited(first, IncidentStatus.RESOLVED, engine.getId()), sessionToken);
        dispatchService.createIncident(newIncident("Second fire", engine.getId()), sessionToken);
        dispatchService.createIncident(newIncident("Unassigned", Incident.NO_UNIT), sessionToken);

        assertEquals(2, dispatchService.findIncidentsByResponder(ann.getId(), null).size());   // resolved included
        assertEquals(1, dispatchService.findIncidentsByResponder(ann.getId(), 1).size());
    }

    @Test
    public void aResponderInNoUnitHasNoIncidents() {
        User ann = addResponder("Ann", CallStatus.Available);

        assertTrue(dispatchService.findIncidentsByResponder(ann.getId(), null).isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void findByResponderWithInvalidIdThrows() {
        dispatchService.findIncidentsByResponder(0, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void findByResponderWithZeroLimitThrows() {
        dispatchService.findIncidentsByResponder(1, 0);
    }
    @Test
    public void createWithSeveralUnitsMarksEveryMemberOfEveryUnitResponding() {
        User ann = addResponder("Ann", CallStatus.Available);
        User ben = addResponder("Ben", CallStatus.Available);
        User cat = addResponder("Cat", CallStatus.Available);
        Unit first = addUnit("Engine 1", IncidentType.FIRE, ann, ben);
        Unit second = addUnit("Engine 2", IncidentType.FIRE, cat);

        Incident created = dispatchService.createIncident(newIncident("Fire", first.getId(), second.getId()), sessionToken);

        assertEquals(List.of(first.getId(), second.getId()), unitsOf(created));
        assertEquals(CallStatus.Responding, statusOf(ann));
        assertEquals(CallStatus.Responding, statusOf(ben));
        assertEquals(CallStatus.Responding, statusOf(cat));
    }

    @Test
    public void createWithOneBusyUnitAmongSeveralChangesNothing() {
        User ann = addResponder("Ann", CallStatus.Available);
        User busy = addResponder("Busy", CallStatus.Available);
        Unit free = addUnit("Engine 1", IncidentType.FIRE, ann);
        Unit taken = addUnit("Engine 2", IncidentType.FIRE, busy);
        dispatchService.createIncident(newIncident("Other fire", taken.getId()), sessionToken);

        assertThrows(FirstResponderUnavailableException.class, () -> dispatchService.createIncident(
                newIncident("Fire", free.getId(), taken.getId()), sessionToken));

        assertEquals(CallStatus.Available, statusOf(ann));   // the free unit was not taken either
    }

    @Test
    public void addingASecondUnitOnUpdateOnlyTakesTheNewUnit() {
        User ann = addResponder("Ann", CallStatus.Available);
        User ben = addResponder("Ben", CallStatus.Available);
        Unit first = addUnit("Engine 1", IncidentType.FIRE, ann);
        Unit second = addUnit("Engine 2", IncidentType.FIRE, ben);
        Incident created = dispatchService.createIncident(newIncident("Fire", first.getId()), sessionToken);

        dispatchService.updateIncident(edited(created, IncidentStatus.NEW, first.getId(), second.getId()), sessionToken);

        assertEquals(List.of(first.getId(), second.getId()), unitsOf(created));
        assertEquals(CallStatus.Responding, statusOf(ann));
        assertEquals(CallStatus.Responding, statusOf(ben));
    }

    @Test
    public void removingOneOfTwoUnitsFreesOnlyThatUnit() {
        User ann = addResponder("Ann", CallStatus.Available);
        User ben = addResponder("Ben", CallStatus.Available);
        Unit first = addUnit("Engine 1", IncidentType.FIRE, ann);
        Unit second = addUnit("Engine 2", IncidentType.FIRE, ben);
        Incident created = dispatchService.createIncident(newIncident("Fire", first.getId(), second.getId()), sessionToken);

        dispatchService.updateIncident(edited(created, IncidentStatus.NEW, first.getId()), sessionToken);

        assertEquals(CallStatus.Responding, statusOf(ann));
        assertEquals(CallStatus.Available, statusOf(ben));
    }

    @Test
    public void resolvingFreesEveryUnitAndReopeningTakesAllAgain() {
        User ann = addResponder("Ann", CallStatus.Available);
        User ben = addResponder("Ben", CallStatus.Available);
        Unit first = addUnit("Engine 1", IncidentType.FIRE, ann);
        Unit second = addUnit("Engine 2", IncidentType.FIRE, ben);
        Incident created = dispatchService.createIncident(newIncident("Fire", first.getId(), second.getId()), sessionToken);

        dispatchService.updateIncident(edited(created, IncidentStatus.RESOLVED, first.getId(), second.getId()), sessionToken);
        assertEquals(CallStatus.Available, statusOf(ann));
        assertEquals(CallStatus.Available, statusOf(ben));

        dispatchService.updateIncident(edited(created, IncidentStatus.IN_PROGRESS, first.getId(), second.getId()), sessionToken);
        assertEquals(CallStatus.Responding, statusOf(ann));
        assertEquals(CallStatus.Responding, statusOf(ben));
    }

    @Test
    public void deleteFreesEveryUnit() {
        User ann = addResponder("Ann", CallStatus.Available);
        User ben = addResponder("Ben", CallStatus.Available);
        Unit first = addUnit("Engine 1", IncidentType.FIRE, ann);
        Unit second = addUnit("Engine 2", IncidentType.FIRE, ben);
        Incident created = dispatchService.createIncident(newIncident("Fire", first.getId(), second.getId()), sessionToken);

        dispatchService.deleteIncident(created.getId(), sessionToken);

        assertEquals(CallStatus.Available, statusOf(ann));
        assertEquals(CallStatus.Available, statusOf(ben));
    }

    @Test
    public void everyUnitOfTheIncidentBeingEditedStaysSelectable() {
        User ann = addResponder("Ann", CallStatus.Available);
        User ben = addResponder("Ben", CallStatus.Available);
        Unit first = addUnit("Engine 1", IncidentType.FIRE, ann);
        Unit second = addUnit("Engine 2", IncidentType.FIRE, ben);
        dispatchService.createIncident(newIncident("Fire", first.getId(), second.getId()), sessionToken);   // both busy

        List<Unit> offered = dispatchService.getAvailableUnits(IncidentType.FIRE, List.of(first.getId(), second.getId()));

        assertTrue(offered.stream().anyMatch(u -> u.getId() == first.getId()));
        assertTrue(offered.stream().anyMatch(u -> u.getId() == second.getId()));
    }

    @Test
    public void updateRecordsEveryAssignedAndReleasedUnitInHistory() {
        User ann = addResponder("Ann", CallStatus.Available);
        User ben = addResponder("Ben", CallStatus.Available);
        User cat = addResponder("Cat", CallStatus.Available);
        Unit first = addUnit("Engine 1", IncidentType.FIRE, ann);
        Unit second = addUnit("Engine 2", IncidentType.FIRE, ben);
        Unit third = addUnit("Engine 3", IncidentType.FIRE, cat);
        HistoryService historyMock = mock(HistoryService.class);
        DispatchService dispatch = new DispatchService(incidentService, userService, unitService, historyMock,mockIncidentQueueService);
        Incident created = dispatch.createIncident(newIncident("Fire", first.getId()), sessionToken);

        dispatch.updateIncident(edited(created, IncidentStatus.NEW, second.getId(), third.getId()), sessionToken);

        verify(historyMock).recordEdit(any(Incident.class), any(Incident.class), eq(sessionToken),
                eq(List.of("Engine 2", "Engine 3")), eq(List.of("Engine 1")));
    }

    // ---------- handing freed units to the queue ----------

    @Test
    public void removingAUnitFromAnOpenIncidentHandsItToTheQueue() {
        User ann = addResponder("Ann", CallStatus.Available);
        Unit engine = addUnit("Engine 1", IncidentType.FIRE, ann);
        Incident created = dispatchService.createIncident(newIncident("Fire", engine.getId()), sessionToken);
        Incident waiting = dispatchService.createIncident(newIncident("Waiting", Incident.NO_UNIT), sessionToken);
        when(mockIncidentQueueService.nextFor(IncidentType.FIRE, created.getId()))
                .thenReturn(incidentService.getById(waiting.getId()));

        dispatchService.updateIncident(edited(created, IncidentStatus.IN_PROGRESS, Incident.NO_UNIT), sessionToken);

        assertEquals(List.of(engine.getId()), unitsOf(waiting));
        assertEquals(CallStatus.Responding, statusOf(ann));
    }

    @Test
    public void deletingAnIncidentHandsItsUnitsToTheQueue() {
        User ann = addResponder("Ann", CallStatus.Available);
        Unit engine = addUnit("Engine 1", IncidentType.FIRE, ann);
        Incident created = dispatchService.createIncident(newIncident("Fire", engine.getId()), sessionToken);
        Incident waiting = dispatchService.createIncident(newIncident("Waiting", Incident.NO_UNIT), sessionToken);
        when(mockIncidentQueueService.nextFor(IncidentType.FIRE, created.getId()))
                .thenReturn(incidentService.getById(waiting.getId()));

        dispatchService.deleteIncident(created.getId(), sessionToken);

        assertEquals(List.of(engine.getId()), unitsOf(waiting));
    }

    @Test
    public void aFreedUnitWithoutRespondersIsNotHandedOut() {
        User ann = addResponder("Ann", CallStatus.Available);
        Unit engine = addUnit("Engine 1", IncidentType.FIRE, ann);
        Incident created = dispatchService.createIncident(newIncident("Fire", engine.getId()), sessionToken);
        Incident waiting = dispatchService.createIncident(newIncident("Waiting", Incident.NO_UNIT), sessionToken);
        when(mockIncidentQueueService.nextFor(any(IncidentType.class), anyInt()))
                .thenReturn(incidentService.getById(waiting.getId()));
        // The unit loses its members behind the service's back (stored data out of step).
        Unit stored = unitService.getById(engine.getId());
        stored.clearAssignedResponders();
        unitRepo.update(stored);

        dispatchService.deleteIncident(created.getId(), sessionToken);

        assertTrue(unitsOf(waiting).isEmpty());
    }

    @Test
    public void handingOutAFreedUnitIsRecordedInHistory() {
        User ann = addResponder("Ann", CallStatus.Available);
        Unit engine = addUnit("Engine 1", IncidentType.FIRE, ann);
        HistoryService historyMock = mock(HistoryService.class);
        DispatchService dispatch = new DispatchService(incidentService, userService, unitService,
                historyMock, mockIncidentQueueService);
        Incident created = dispatch.createIncident(newIncident("Fire", engine.getId()), sessionToken);
        Incident waiting = dispatch.createIncident(newIncident("Waiting", Incident.NO_UNIT), sessionToken);
        when(mockIncidentQueueService.nextFor(IncidentType.FIRE, created.getId()))
                .thenReturn(incidentService.getById(waiting.getId()));

        dispatch.updateIncident(edited(created, IncidentStatus.RESOLVED, engine.getId()), sessionToken);

        verify(historyMock).recordEdit(argThat(i -> i != null && i.getId() == waiting.getId()),
                any(Incident.class), eq(sessionToken), eq(List.of("Engine 1")), eq(List.of()));
    }
}
