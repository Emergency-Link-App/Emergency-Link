package com.example.emergencylink.business.services;

import static org.junit.Assert.assertEquals;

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
import com.example.emergencylink.objects.User;
import com.example.emergencylink.persistence.fake.StubCredentialRepository;
import com.example.emergencylink.persistence.fake.StubIncidentRepository;
import com.example.emergencylink.persistence.fake.StubUserRepository;
import com.example.emergencylink.testutil.TestUser;


import org.junit.Before;
import org.junit.Test;


public class DispatchServiceTest {
    private UserService userService;
    private IncidentService incidentService;
    private DispatchService dispatch;
    @Before
    public void setup(){
        this.userService = new UserService(new StubUserRepository(), new FakeHasher(), new StubCredentialRepository());
        this.incidentService = new IncidentService(new StubIncidentRepository());
        this.dispatch = new DispatchService(incidentService, userService);
    }


    //Test updating first responders
    @Test()
    public void testAddingFirstResponderUpdatesStatus(){
        Incident existing = incidentService.getById(1);
        existing.addAssignedResponder(userService.getById(1).getId());
        dispatch.updateIncident(existing);
        User user = userService.getById(1);
        assertEquals(CallStatus.Responding,user.getCallStatus());
    }

    //Test updating first responders
    @Test()
    public void testRemovingFirstResponderUpdatesStatus(){
        Incident existing = incidentService.getById(2);
        existing.removeAssignedResponder(userService.getById(3).getId());
        dispatch.updateIncident(existing);
        User user = userService.getById(3);


        assertEquals(CallStatus.Available,user.getCallStatus());
    }
    @Test(expected = IllegalArgumentException.class)
    public void testUpdateWithNullIncidentThrowsException(){
        dispatch.updateIncident(null);
    }

    @Test(expected = InvalidIdException.class)
    public void testUpdateWithNewIncidentThrowsException(){
        Incident newIncident = new Incident();
        dispatch.updateIncident(newIncident);
    }

    @Test
    public void testCreatingIncidentUpdatesFirstResponderStatus(){
        Incident incident = new Incident("Title", "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);
        User user = userService.add(TestUser.aFirstResponder().build());
        int newId = user.getId();
        incident.addAssignedResponder(newId);
        dispatch.createIncident(incident);

        User userCheck = userService.getById(newId);
        assertEquals(CallStatus.Responding, userCheck.getCallStatus());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateWithNullIncidentThrowsException(){
        IncidentService incidentService = new IncidentService(new StubIncidentRepository());
        DispatchService dispatch = new DispatchService(incidentService, userService);
        dispatch.createIncident(null);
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
        dispatch.createIncident(new Incident("Title", "Description", "Location",
                null, IncidentType.FIRE, IncidentPriority.LOW));
    }

    @Test(expected = InvalidIncidentException.class)
    public void testCreateAsResolvedIsRejected() {
        dispatch.createIncident(new Incident("Title", "Description", "Location",
                IncidentStatus.RESOLVED, IncidentType.FIRE, IncidentPriority.LOW));
    }

    @Test(expected = FirstResponderUnavailableException.class)
    public void testCreateWithRespondingResponderIsRejected() {
        User busy = addResponder("Busy", CallStatus.Responding);

        dispatch.createIncident(newIncident("Fire", busy.getId()));
    }

    @Test(expected = FirstResponderUnavailableException.class)
    public void testCreateWithUnavailableResponderIsRejected() {
        User off = addResponder("Off", CallStatus.Unavailable);

        dispatch.createIncident(newIncident("Fire", off.getId()));
    }

    @Test(expected = UserTypeMismatchException.class)
    public void testCreateWithDispatcherAsResponderIsRejected() {
        User dispatcher = userService.add(User.Dispatcher("Peggy", "Hill", "phill_unit"));

        dispatch.createIncident(newIncident("Fire", dispatcher.getId()));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateWithUnknownUserIsRejected() {
        dispatch.createIncident(newIncident("Fire", 9999));
    }

    @Test
    public void testInvalidCreateDoesNotChangeResponderStatus() {
        User responder = addResponder("Free", CallStatus.Available);

        try {
            dispatch.createIncident(newIncident("", responder.getId()));   // blank title
            org.junit.Assert.fail("Expected the blank title to be rejected");
        } catch (InvalidIncidentException expected) {
            // rejected
        }

        assertEquals(CallStatus.Available, statusOf(responder));
    }

// ---------- updateIncident ----------

    @Test(expected = IncidentDoesNotExistException.class)
    public void testUpdateUnknownIncidentThrows() {
        dispatch.updateIncident(new Incident(9999, "Ghost", "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW));
    }

    @Test
    public void testEditingIncidentKeepsItsResponderAssigned() {
        User responder = addResponder("Keeper", CallStatus.Available);
        Incident created = dispatch.createIncident(newIncident("Fire", responder.getId()));

        // The responder is Responding, but is already on this incident, so this must not be rejected.
        dispatch.updateIncident(edited(created, IncidentStatus.IN_PROGRESS, responder.getId()));

        assertEquals(CallStatus.Responding, statusOf(responder));
    }

    @Test
    public void testRemovingResponderFreesThem() {
        User responder = addResponder("Leaver", CallStatus.Available);
        Incident created = dispatch.createIncident(newIncident("Fire", responder.getId()));

        dispatch.updateIncident(edited(created, IncidentStatus.NEW));

        assertEquals(CallStatus.Available, statusOf(responder));
    }

    @Test
    public void testSwappingRespondersUpdatesBothStatuses() {
        User first = addResponder("First", CallStatus.Available);
        User second = addResponder("Second", CallStatus.Available);
        Incident created = dispatch.createIncident(newIncident("Fire", first.getId()));

        dispatch.updateIncident(edited(created, IncidentStatus.NEW, second.getId()));

        assertEquals(CallStatus.Available, statusOf(first));
        assertEquals(CallStatus.Responding, statusOf(second));
    }

    @Test
    public void testResolvingIncidentFreesResponder() {
        User responder = addResponder("Finisher", CallStatus.Available);
        Incident created = dispatch.createIncident(newIncident("Fire", responder.getId()));

        dispatch.updateIncident(edited(created, IncidentStatus.RESOLVED, responder.getId()));

        assertEquals(CallStatus.Available, statusOf(responder));
    }

    @Test(expected = FirstResponderUnavailableException.class)
    public void testAddingBusyResponderOnUpdateIsRejected() {
        User busy = addResponder("Busy", CallStatus.Available);
        dispatch.createIncident(newIncident("First fire", busy.getId()));
        Incident second = dispatch.createIncident(newIncident("Second fire"));

        dispatch.updateIncident(edited(second, IncidentStatus.NEW, busy.getId()));
    }

    @Test
    public void testRejectedUpdateChangesNoResponderStatus() {
        User assigned = addResponder("Assigned", CallStatus.Available);
        User newcomer = addResponder("Newcomer", CallStatus.Available);
        Incident created = dispatch.createIncident(newIncident("Fire", assigned.getId()));

        // Swap responders, but with a blank title so the save is rejected.
        Incident invalid = new Incident(created.getId(), "", "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);
        invalid.addAssignedResponder(newcomer.getId());

        try {
            dispatch.updateIncident(invalid);
            org.junit.Assert.fail("Expected the blank title to be rejected");
        } catch (InvalidIncidentException expected) {
            // rejected
        }

        assertEquals(CallStatus.Responding, statusOf(assigned));   // not freed
        assertEquals(CallStatus.Available, statusOf(newcomer));    // not taken
    }
}
