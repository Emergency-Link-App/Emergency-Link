package com.example.emergencylink.business.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import com.example.emergencylink.Exceptions.FirstResponderUnavailableException;
import com.example.emergencylink.Exceptions.IncidentDoesNotExistException;
import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.Exceptions.UserTypeMismatchException;
import com.example.emergencylink.business.util.FakeHasher;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.persistence.fake.StubCredentialRepository;
import com.example.emergencylink.persistence.fake.StubHistoryRepo;
import com.example.emergencylink.persistence.fake.StubIncidentRepository;
import com.example.emergencylink.persistence.fake.StubUserRepository;
import com.example.emergencylink.testutil.TestUser;
import org.junit.Before;
import org.junit.Test;

import java.time.Clock;
import java.time.Instant;
public class DispatchServiceTest {
    private DispatchService dispatchService;
    private IncidentService incidentService;
    private UserService userService;
    private SessionToken sessionToken;


    @Before
    public void setUp(){
        Clock clock = mock(Clock.class);
        when(clock.instant()).thenReturn(Instant.parse("2026-01-01T00:00:00Z"));
        this.userService = new UserService(new StubUserRepository(), new FakeHasher(), new StubCredentialRepository());
        this.incidentService = new IncidentService(new StubIncidentRepository(),clock);
        this.dispatchService = new DispatchService(incidentService, userService,
                new HistoryService(new StubHistoryRepo()));
        sessionToken = new SessionToken(1,"TimAllen","Allen","Tim", UserType.Dispatcher);
    }

    //Test updating first responders
    @Test()
    public void testAddingFirstResponderUpdatesStatus(){

        Incident existing = incidentService.getById(1);
        existing.addAssignedResponder(userService.getById(1).getId());
        dispatchService.updateIncident(existing, sessionToken);
        User user = userService.getById(1);
        assertEquals(CallStatus.Responding,user.getCallStatus());
    }

    //Test updating first responders
    @Test()
    public void testRemovingFirstResponderUpdatesStatus(){
        Incident existing = incidentService.getById(2);
        existing.removeAssignedResponder(userService.getById(3).getId());
        dispatchService.updateIncident(existing,sessionToken);
        User user = userService.getById(3);


        assertEquals(CallStatus.Available,user.getCallStatus());
    }
    @Test(expected = IllegalArgumentException.class)
    public void testUpdateWithNullIncidentThrowsException(){
        dispatchService.updateIncident(null, sessionToken);
    }

    @Test(expected = InvalidIdException.class)
    public void testUpdateWithNewIncidentThrowsException(){
        Incident newIncident = new Incident();
        dispatchService.updateIncident(newIncident, sessionToken);
    }

    @Test
    public void testCreatingIncidentUpdatesFirstResponderStatus(){
        Incident incident = new Incident("Title", "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);
        User user = userService.add(TestUser.aFirstResponder().build());
        int newId = user.getId();
        incident.addAssignedResponder(newId);
        dispatchService.createIncident(incident,sessionToken);

        User userCheck = userService.getById(newId);
        assertEquals(CallStatus.Responding, userCheck.getCallStatus());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateWithNullIncidentThrowsException(){
        dispatchService.createIncident(null,sessionToken);
    }

    @Test
    public void createIncidentRecordsHistoryForAddedIncident(){
        IncidentService incidentMock = mock(IncidentService.class);
        HistoryService historyMock = mock(HistoryService.class);
        DispatchService dispatchService1 = new DispatchService(incidentMock, userService,historyMock);
        Incident input = new Incident(0, "T", "D", "L", IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW);
        Incident saved = new Incident(5, "T", "D", "L", IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW);
        when(incidentMock.add(input)).thenReturn(saved);
        Incident result = dispatchService1.createIncident(input, sessionToken);

        assertSame(saved, result);
        verify(historyMock).recordCreate(saved,sessionToken);
    }

    // ---------- helpers (use their own data, not the stub's seed data) ----------

    private User addResponder(String name, CallStatus status) {
        return userService.add(User.FirstResponder(name, "Test", name.toLowerCase() + "_unit",
                status, IncidentType.FIRE));
    }

    private Incident newIncident(String title, int... responderIds) {
        Incident incident = new Incident(title, "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);
        for (int id : responderIds) {
            incident.addAssignedResponder(id);
        }
        return incident;
    }

    // An edited copy of an incident (same id) holding exactly the given responders.
    private Incident edited(Incident original, IncidentStatus status, int... responderIds) {
        Incident copy = new Incident(original.getId(), original.getTitle(), original.getDescription(),
                original.getLocation(), status, original.getType(), original.getPriority());
        for (int id : responderIds) {
            copy.addAssignedResponder(id);
        }
        return copy;
    }

    private CallStatus statusOf(User user) {
        return userService.getById(user.getId()).getCallStatus();
    }

// ---------- createIncident ----------

    @Test(expected = InvalidIncidentException.class)
    public void testCreateWithNullStatusIsRejected() {
        dispatchService.createIncident(new Incident("Title", "Description", "Location",
                null, IncidentType.FIRE, IncidentPriority.LOW), sessionToken);
    }

    @Test(expected = InvalidIncidentException.class)
    public void testCreateAsResolvedIsRejected() {
        dispatchService.createIncident(new Incident("Title", "Description", "Location",
                IncidentStatus.RESOLVED, IncidentType.FIRE, IncidentPriority.LOW),sessionToken);
    }

    @Test(expected = FirstResponderUnavailableException.class)
    public void testCreateWithRespondingResponderIsRejected() {
        User busy = addResponder("Busy", CallStatus.Responding);

        dispatchService.createIncident(newIncident("Fire", busy.getId()),sessionToken);
    }

    @Test(expected = FirstResponderUnavailableException.class)
    public void testCreateWithUnavailableResponderIsRejected() {
        User off = addResponder("Off", CallStatus.Unavailable);

        dispatchService.createIncident(newIncident("Fire", off.getId()),sessionToken);
    }

    @Test(expected = UserTypeMismatchException.class)
    public void testCreateWithDispatcherAsResponderIsRejected() {
        User dispatcher = userService.add(User.Dispatcher("Peggy", "Hill", "phill_unit"));

        dispatchService.createIncident(newIncident("Fire", dispatcher.getId()),sessionToken);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateWithUnknownUserIsRejected() {
        dispatchService.createIncident(newIncident("Fire", 9999),sessionToken);
    }

    @Test
    public void testInvalidCreateDoesNotChangeResponderStatus() {
        User responder = addResponder("Free", CallStatus.Available);

        try {
            dispatchService.createIncident(newIncident("", responder.getId()),sessionToken);   // blank title
            org.junit.Assert.fail("Expected the blank title to be rejected");
        } catch (InvalidIncidentException expected) {
            // rejected
        }

        assertEquals(CallStatus.Available, statusOf(responder));
    }

// ---------- updateIncident ----------

    @Test(expected = IncidentDoesNotExistException.class)
    public void testUpdateUnknownIncidentThrows() {
        dispatchService.updateIncident(new Incident(9999, "Ghost", "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW), sessionToken);
    }

    @Test
    public void testEditingIncidentKeepsItsResponderAssigned() {
        User responder = addResponder("Keeper", CallStatus.Available);
        Incident created = dispatchService.createIncident(newIncident("Fire", responder.getId()),sessionToken);

        // The responder is Responding, but is already on this incident, so this must not be rejected.
        dispatchService.updateIncident(edited(created, IncidentStatus.IN_PROGRESS, responder.getId()), sessionToken);

        assertEquals(CallStatus.Responding, statusOf(responder));
    }

    @Test
    public void testRemovingResponderFreesThem() {
        User responder = addResponder("Leaver", CallStatus.Available);
        Incident created = dispatchService.createIncident(newIncident("Fire", responder.getId()),sessionToken);

        dispatchService.updateIncident(edited(created, IncidentStatus.NEW), sessionToken);

        assertEquals(CallStatus.Available, statusOf(responder));
    }

    @Test
    public void testSwappingRespondersUpdatesBothStatuses() {
        User first = addResponder("First", CallStatus.Available);
        User second = addResponder("Second", CallStatus.Available);
        Incident created = dispatchService.createIncident(newIncident("Fire", first.getId()),sessionToken);

        dispatchService.updateIncident(edited(created, IncidentStatus.NEW, second.getId()), sessionToken);

        assertEquals(CallStatus.Available, statusOf(first));
        assertEquals(CallStatus.Responding, statusOf(second));
    }

    @Test
    public void testResolvingIncidentFreesResponder() {
        User responder = addResponder("Finisher", CallStatus.Available);
        Incident created = dispatchService.createIncident(newIncident("Fire", responder.getId()),sessionToken);

        dispatchService.updateIncident(edited(created, IncidentStatus.RESOLVED, responder.getId()), sessionToken);

        assertEquals(CallStatus.Available, statusOf(responder));
    }

    @Test(expected = FirstResponderUnavailableException.class)
    public void testAddingBusyResponderOnUpdateIsRejected() {
        User busy = addResponder("Busy", CallStatus.Available);
        dispatchService.createIncident(newIncident("First fire", busy.getId()),sessionToken);
        Incident second = dispatchService.createIncident(newIncident("Second fire"),sessionToken);

        dispatchService.updateIncident(edited(second, IncidentStatus.NEW, busy.getId()), sessionToken);
    }

    @Test
    public void testRejectedUpdateChangesNoResponderStatus() {
        User assigned = addResponder("Assigned", CallStatus.Available);
        User newcomer = addResponder("Newcomer", CallStatus.Available);
        Incident created = dispatchService.createIncident(newIncident("Fire", assigned.getId()),sessionToken);

        // Swap responders, but with a blank title so the save is rejected.
        Incident invalid = new Incident(created.getId(), "", "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);
        invalid.addAssignedResponder(newcomer.getId());

        try {
            dispatchService.updateIncident(invalid,sessionToken);
            org.junit.Assert.fail("Expected the blank title to be rejected");
        } catch (InvalidIncidentException expected) {
            // rejected
        }

        assertEquals(CallStatus.Responding, statusOf(assigned));   // not freed
        assertEquals(CallStatus.Available, statusOf(newcomer));    // not taken
    }
    @Test
    public void testDeleteFreesTheResponder() {
        User responder = addResponder("Deleter", CallStatus.Available);
        Incident created = dispatchService.createIncident(newIncident("Fire", responder.getId()), sessionToken);

        dispatchService.deleteIncident(created.getId(), sessionToken);

        assertNull(incidentService.getById(created.getId()));
        assertEquals(CallStatus.Available, statusOf(responder));
    }

    @Test
    public void testDeleteResolvedIncidentIsRejectedAndChangesNothing() {
        User responder = addResponder("Resolver", CallStatus.Available);
        Incident created = dispatchService.createIncident(newIncident("Fire", responder.getId()), sessionToken);
        dispatchService.updateIncident(edited(created, IncidentStatus.RESOLVED, responder.getId()), sessionToken);

        try {
            dispatchService.deleteIncident(created.getId(), sessionToken);
            org.junit.Assert.fail("Expected IllegalStateException");
        } catch (IllegalStateException expected) {
            // rejected
        }

        assertEquals(IncidentStatus.RESOLVED, incidentService.getById(created.getId()).getStatus());
    }

    @Test(expected = IncidentDoesNotExistException.class)
    public void testDeleteUnknownIncidentThrows() {
        dispatchService.deleteIncident(9999, sessionToken);
    }

    @Test(expected = InvalidIdException.class)
    public void testDeleteWithInvalidIdThrows() {
        dispatchService.deleteIncident(0, sessionToken);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDeleteWithNullTokenThrows() {
        dispatchService.deleteIncident(1, null);
    }
}
