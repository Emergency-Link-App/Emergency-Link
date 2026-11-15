package com.example.emergencylink.integration.business.services;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.emergencylink.Exceptions.FirstResponderUnavailableException;
import com.example.emergencylink.Exceptions.IncidentDoesNotExistException;
import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.Exceptions.UserTypeMismatchException;
import com.example.emergencylink.business.services.DispatchService;
import com.example.emergencylink.business.services.IncidentService;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.business.util.FakeHasher;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.persistence.fake.StubCredentialRepository;
import com.example.emergencylink.persistence.real.AppDatabaseHelper;
import com.example.emergencylink.persistence.real.SQLIncidentRepository;
import com.example.emergencylink.persistence.real.SQLUserRepository;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RunWith(AndroidJUnit4.class)
public class IncidentServiceIntegrationTest {

    private AppDatabaseHelper dbHelper;
    private UserService userService;
    private IncidentService incidentService;
    private DispatchService dispatch;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();

        dbHelper = new AppDatabaseHelper(context, null);
        userService = new UserService(
                new SQLUserRepository(dbHelper),
                new FakeHasher(),
                new StubCredentialRepository());
        incidentService = new IncidentService(new SQLIncidentRepository(dbHelper));
        dispatch = new DispatchService(incidentService, userService);

        userService.add(User.FirstResponder("Bobby", "Hill", "bhill", CallStatus.Available, IncidentType.FIRE));
        userService.add(User.FirstResponder("Lilly", "Smith", "lsmith", CallStatus.Available, IncidentType.EMT));
        userService.add(User.Dispatcher("Peggy", "Hill", "phill"));
    }

    @After
    public void tearDown() {
        dbHelper.close();
    }

    // Looks up a seeded user's id by first name, so tests don't hardcode ids.
    private int idOf(String firstName) {
        for (User user : userService.getAll()) {
            if (user.getFirstName().equals(firstName)) {
                return user.getId();
            }
        }
        throw new AssertionError("No user named " + firstName);
    }

    private Incident newIncident(String title) {
        return new Incident(title, "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);
    }

    // Builds an edited copy of an incident (same id) with exactly the given responders.
    private Incident edited(Incident original, String title, IncidentStatus status, int... responderIds) {
        Incident copy = new Incident(original.getId(), title, original.getDescription(),
                original.getLocation(), status, original.getType(), original.getPriority());
        for (int id : responderIds) {
            copy.addAssignedResponder(id);
        }
        return copy;
    }

    // Creates an incident that has the given responder assigned.
    private Incident createWithResponder(String title, String responderName) {
        Incident incident = newIncident(title);
        incident.addAssignedResponder(idOf(responderName));
        return dispatch.dispatchIncident(incident);
    }

    @Test
    public void testCreatedIncidentGetsAnId() {
        Incident created = dispatch.dispatchIncident(newIncident("Warehouse fire"));

        assertTrue(created.getId() > 0);
    }

    @Test
    public void testCreatedIncidentIsSavedWithAllFields() {
        Incident created = dispatch.dispatchIncident(new Incident(
                "Warehouse fire", "Smoke visible", "12 Main St",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW));

        Incident loaded = incidentService.getById(created.getId());

        assertEquals("Warehouse fire", loaded.getTitle());
        assertEquals("Smoke visible", loaded.getDescription());
        assertEquals("12 Main St", loaded.getLocation());
        assertEquals(IncidentStatus.NEW, loaded.getStatus());
        assertEquals(IncidentType.FIRE, loaded.getType());
        assertEquals(IncidentPriority.LOW, loaded.getPriority());
    }

    @Test
    public void testCreatedIncidentKeepsAssignedResponder() {
        Incident incident = newIncident("Warehouse fire");
        incident.addAssignedResponder(idOf("Bobby"));

        Incident created = dispatch.dispatchIncident(incident);

        Incident loaded = incidentService.getById(created.getId());
        assertEquals(Arrays.asList(idOf("Bobby")), loaded.getAssignedResponders());
    }

    @Test
    public void testIncidentWithoutRespondersHasEmptyList() {
        Incident created = dispatch.dispatchIncident(newIncident("Warehouse fire"));

        Incident loaded = incidentService.getById(created.getId());
        assertTrue(loaded.getAssignedResponders().isEmpty());
    }

    @Test
    public void testCreatingIncidentMarksResponderAsResponding() {
        Incident incident = newIncident("Warehouse fire");
        incident.addAssignedResponder(idOf("Bobby"));

        dispatch.dispatchIncident(incident);

        assertEquals(CallStatus.Responding, userService.getById(idOf("Bobby")).getCallStatus());
    }

    @Test
    public void testGetAllKeepsEachIncidentsOwnResponders() {
        Incident first = newIncident("First");
        first.addAssignedResponder(idOf("Bobby"));
        dispatch.dispatchIncident(first);

        Incident second = newIncident("Second");
        second.addAssignedResponder(idOf("Lilly"));
        dispatch.dispatchIncident(second);

        dispatch.dispatchIncident(newIncident("Third"));   // no responders

        Map<String, List<Integer>> respondersByTitle = new HashMap<>();
        for (Incident incident : incidentService.getAll()) {
            respondersByTitle.put(incident.getTitle(), incident.getAssignedResponders());
        }

        assertEquals(3, respondersByTitle.size());
        assertEquals(Arrays.asList(idOf("Bobby")), respondersByTitle.get("First"));
        assertEquals(Arrays.asList(idOf("Lilly")), respondersByTitle.get("Second"));
        assertTrue(respondersByTitle.get("Third").isEmpty());
    }

    @Test
    public void testGetByIdReturnsNullForUnknownIncident() {
        assertNull(incidentService.getById(9999));
    }

    @Test(expected = InvalidIdException.class)
    public void testGetByIdWithInvalidIdThrows() {
        incidentService.getById(0);
    }

    @Test
    public void testInvalidIncidentDoesNotMarkResponderAsResponding() {
        Incident invalid = new Incident("", "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);
        invalid.addAssignedResponder(idOf("Bobby"));

        try {
            dispatch.dispatchIncident(invalid);
            fail("Expected the blank title to be rejected");
        } catch (InvalidIncidentException expected) {
            // validation rejects the incident
        }

        assertEquals(CallStatus.Available, userService.getById(idOf("Bobby")).getCallStatus());
        assertTrue(incidentService.getAll().isEmpty());
    }

    @Test
    public void testUpdatedFieldsAreSaved() {
        Incident created = dispatch.dispatchIncident(newIncident("Warehouse fire"));

        dispatch.updateIncident(edited(created, "Warehouse fire (updated)", IncidentStatus.IN_PROGRESS));

        Incident loaded = incidentService.getById(created.getId());
        assertEquals("Warehouse fire (updated)", loaded.getTitle());
        assertEquals(IncidentStatus.IN_PROGRESS, loaded.getStatus());
    }

    @Test
    public void testAddingResponderOnUpdateIsSavedAndMarksResponding() {
        Incident created = dispatch.dispatchIncident(newIncident("Warehouse fire"));

        dispatch.updateIncident(edited(created, "Warehouse fire", IncidentStatus.NEW, idOf("Bobby")));

        Incident loaded = incidentService.getById(created.getId());
        assertEquals(Arrays.asList(idOf("Bobby")), loaded.getAssignedResponders());
        assertEquals(CallStatus.Responding, userService.getById(idOf("Bobby")).getCallStatus());
    }

    @Test
    public void testSwappingResponderUpdatesBothStatuses() {
        Incident created = createWithResponder("Warehouse fire", "Bobby");

        dispatch.updateIncident(edited(created, "Warehouse fire", IncidentStatus.NEW, idOf("Lilly")));

        Incident loaded = incidentService.getById(created.getId());
        assertEquals(Arrays.asList(idOf("Lilly")), loaded.getAssignedResponders());
        assertEquals(CallStatus.Available, userService.getById(idOf("Bobby")).getCallStatus());
        assertEquals(CallStatus.Responding, userService.getById(idOf("Lilly")).getCallStatus());
    }

    @Test
    public void testRemovingResponderFreesThem() {
        Incident created = createWithResponder("Warehouse fire", "Bobby");

        dispatch.updateIncident(edited(created, "Warehouse fire", IncidentStatus.NEW));

        assertTrue(incidentService.getById(created.getId()).getAssignedResponders().isEmpty());
        assertEquals(CallStatus.Available, userService.getById(idOf("Bobby")).getCallStatus());
    }

    @Test
    public void testResolvingIncidentFreesResponder() {
        Incident created = createWithResponder("Warehouse fire", "Bobby");

        dispatch.updateIncident(edited(created, "Warehouse fire", IncidentStatus.RESOLVED, idOf("Bobby")));

        assertEquals(IncidentStatus.RESOLVED, incidentService.getById(created.getId()).getStatus());
        assertEquals(CallStatus.Available, userService.getById(idOf("Bobby")).getCallStatus());
    }

    @Test
    public void testReopeningIncidentRetakesResponder() {
        Incident created = createWithResponder("Warehouse fire", "Bobby");
        dispatch.updateIncident(edited(created, "Warehouse fire", IncidentStatus.RESOLVED, idOf("Bobby")));

        dispatch.updateIncident(edited(created, "Warehouse fire", IncidentStatus.IN_PROGRESS, idOf("Bobby")));

        assertEquals(CallStatus.Responding, userService.getById(idOf("Bobby")).getCallStatus());
    }

    @Test(expected = FirstResponderUnavailableException.class)
    public void testReopeningFailsWhenResponderIsBusyElsewhere() {
        Incident first = createWithResponder("First fire", "Bobby");
        dispatch.updateIncident(edited(first, "First fire", IncidentStatus.RESOLVED, idOf("Bobby")));

        createWithResponder("Second fire", "Bobby");   // Bobby is busy again

        dispatch.updateIncident(edited(first, "First fire", IncidentStatus.IN_PROGRESS, idOf("Bobby")));
    }

    @Test
    public void testAddingBusyResponderOnUpdateIsRejected() {
        createWithResponder("First fire", "Bobby");
        Incident second = dispatch.dispatchIncident(newIncident("Second fire"));

        try {
            dispatch.updateIncident(edited(second, "Second fire", IncidentStatus.NEW, idOf("Bobby")));
            fail("Expected Bobby to be rejected as unavailable");
        } catch (FirstResponderUnavailableException expected) {
            // rejected, so the second incident must not have gained a responder
        }

        assertTrue(incidentService.getById(second.getId()).getAssignedResponders().isEmpty());
    }

    @Test(expected = IncidentDoesNotExistException.class)
    public void testUpdatingUnknownIncidentThrows() {
        Incident ghost = new Incident(9999, "Ghost", "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);

        dispatch.updateIncident(ghost);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUpdatingNullIncidentThrows() {
        dispatch.updateIncident(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreatingNullIncidentThrows() {
        dispatch.dispatchIncident(null);
    }

    @Test(expected = InvalidIncidentException.class)
    public void testCreatingWithBlankTitleIsRejected() {
        dispatch.dispatchIncident(new Incident("", "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW));
    }

    @Test(expected = InvalidIncidentException.class)
    public void testCreatingWithBlankLocationIsRejected() {
        dispatch.dispatchIncident(new Incident("Title", "Description", "",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW));
    }

    @Test(expected = InvalidIncidentException.class)
    public void testCreatingWithoutStatusIsRejected() {
        dispatch.dispatchIncident(new Incident("Title", "Description", "Location",
                null, IncidentType.FIRE, IncidentPriority.LOW));
    }

    @Test(expected = InvalidIncidentException.class)
    public void testCreatingAsResolvedIsRejected() {
        dispatch.dispatchIncident(new Incident("Title", "Description", "Location",
                IncidentStatus.RESOLVED, IncidentType.FIRE, IncidentPriority.LOW));
    }

    @Test(expected = UserTypeMismatchException.class)
    public void testAssigningDispatcherAsResponderIsRejected() {
        Incident incident = newIncident("Warehouse fire");
        incident.addAssignedResponder(idOf("Peggy"));

        dispatch.dispatchIncident(incident);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAssigningUnknownUserIsRejected() {
        Incident incident = newIncident("Warehouse fire");
        incident.addAssignedResponder(9999);

        dispatch.dispatchIncident(incident);
    }

    @Test(expected = FirstResponderUnavailableException.class)
    public void testAssigningBusyResponderOnCreateIsRejected() {
        createWithResponder("First fire", "Bobby");

        createWithResponder("Second fire", "Bobby");
    }

    @Test
    public void testRejectedCreateSavesNothing() {
        Incident incident = newIncident("Warehouse fire");
        incident.addAssignedResponder(idOf("Peggy"));

        try {
            dispatch.dispatchIncident(incident);
            fail("Expected the Dispatcher to be rejected");
        } catch (UserTypeMismatchException expected) {
            // rejected
        }

        assertTrue(incidentService.getAll().isEmpty());
    }

    @Test(expected = InvalidIncidentException.class)
    public void testUpdatingToBlankTitleIsRejected() {
        Incident created = dispatch.dispatchIncident(newIncident("Warehouse fire"));

        dispatch.updateIncident(edited(created, "", IncidentStatus.NEW));
    }

    @Test
    public void testRejectedUpdateLeavesStoredIncidentUnchanged() {
        Incident created = dispatch.dispatchIncident(newIncident("Warehouse fire"));

        try {
            dispatch.updateIncident(edited(created, "", IncidentStatus.RESOLVED));
            fail("Expected the blank title to be rejected");
        } catch (InvalidIncidentException expected) {
            // rejected
        }

        Incident loaded = incidentService.getById(created.getId());
        assertEquals("Warehouse fire", loaded.getTitle());
        assertEquals(IncidentStatus.NEW, loaded.getStatus());
    }

    @Test
    public void testRejectedUpdateDoesNotMarkNewResponderAsResponding() {
        Incident created = dispatch.dispatchIncident(newIncident("Warehouse fire"));

        try {
            dispatch.updateIncident(edited(created, "", IncidentStatus.NEW, idOf("Lilly")));
            fail("Expected the blank title to be rejected");
        } catch (InvalidIncidentException expected) {
            // rejected
        }

        // Lilly was never actually assigned, so she must still be available.
        assertEquals(CallStatus.Available, userService.getById(idOf("Lilly")).getCallStatus());
    }

    @Test
    public void testRejectedUpdateDoesNotFreeRemovedResponder() {
        Incident created = createWithResponder("Warehouse fire", "Bobby");

        try {
            dispatch.updateIncident(edited(created, "", IncidentStatus.NEW));   // removes Bobby, blank title
            fail("Expected the blank title to be rejected");
        } catch (InvalidIncidentException expected) {
            // rejected
        }

        // The save failed, so Bobby is still assigned and must still be responding.
        assertEquals(Arrays.asList(idOf("Bobby")),
                incidentService.getById(created.getId()).getAssignedResponders());
        assertEquals(CallStatus.Responding, userService.getById(idOf("Bobby")).getCallStatus());
    }
}
