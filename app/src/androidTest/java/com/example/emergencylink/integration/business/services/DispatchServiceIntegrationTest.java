package com.example.emergencylink.integration.business.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.emergencylink.Exceptions.FirstResponderUnavailableException;
import com.example.emergencylink.business.services.DispatchService;
import com.example.emergencylink.business.services.HistoryService;
import com.example.emergencylink.business.services.IncidentService;
import com.example.emergencylink.business.services.UserService;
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
import com.example.emergencylink.persistence.real.AppDatabaseHelper;
import com.example.emergencylink.persistence.real.SQLIncidentRepository;
import com.example.emergencylink.persistence.real.SQLUserRepository;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@RunWith(AndroidJUnit4.class)
public class DispatchServiceIntegrationTest {

    private AppDatabaseHelper dbHelper;
    private UserService userService;
    private IncidentService incidentService;
    private DispatchService dispatch;
    private HistoryService histService;
    private SessionToken sessionToken;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();

        dbHelper = new AppDatabaseHelper(context, null);

        //TODO ADD REALHASHER AND SQL CREDS REPO
        userService = new UserService(new SQLUserRepository(dbHelper), new FakeHasher(), new StubCredentialRepository());
        incidentService = new IncidentService(new SQLIncidentRepository(dbHelper), Clock.systemUTC());
        histService = new HistoryService(new StubHistoryRepo());
        dispatch = new DispatchService(incidentService, userService,histService);

        userService.add(User.FirstResponder("Bobby", "Hill", "bhill", CallStatus.Available, IncidentType.FIRE));
        userService.add(User.FirstResponder("Lilly", "Smith", "lsmith", CallStatus.Available, IncidentType.EMT));
        userService.add(User.FirstResponder("Pan", "Rogers", "progers", CallStatus.Available, IncidentType.POLICE));
        sessionToken = new SessionToken(1,"test","test","Test", UserType.Dispatcher);
    }

    @After
    public void tearDown() {
        dbHelper.close();
    }

    // ---------- helpers ----------

    private int idOf(String firstName) {
        for (User user : userService.getAll()) {
            if (user.getFirstName().equals(firstName)) {
                return user.getId();
            }
        }
        throw new AssertionError("No user named " + firstName);
    }

    private CallStatus statusOf(String firstName) {
        return userService.getById(idOf(firstName)).getCallStatus();
    }

    // Sorted ids for the given names, so assertions don't depend on row order.
    private List<Integer> idsOf(String... names) {
        List<Integer> ids = new ArrayList<>();
        for (String name : names) {
            ids.add(idOf(name));
        }
        Collections.sort(ids);
        return ids;
    }

    private List<Integer> sorted(List<Integer> ids) {
        List<Integer> copy = new ArrayList<>(ids);
        Collections.sort(copy);
        return copy;
    }

    private Incident newIncident(String title) {
        return new Incident(title, "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);
    }

    private Incident createWithResponders(String title, String... names) {
        Incident incident = newIncident(title);
        for (String name : names) {
            incident.addAssignedResponder(idOf(name));
        }
        return dispatch.createIncident(incident,sessionToken);
    }

    // An edited copy of an incident (same id) with exactly the given responders.
    private Incident edited(Incident original, String title, IncidentStatus status, String... names) {
        Incident copy = new Incident(original.getId(), title, original.getDescription(),
                original.getLocation(), status, original.getType(), original.getPriority());
        for (String name : names) {
            copy.addAssignedResponder(idOf(name));
        }
        return copy;
    }

    // ---------- several responders on one incident ----------

    @Test
    public void testCreatingWithTwoRespondersAssignsBoth() {
        Incident created = createWithResponders("Warehouse fire", "Bobby", "Lilly");

        List<Integer> saved = incidentService.getById(created.getId()).getAssignedResponders();
        assertEquals(idsOf("Bobby", "Lilly"), sorted(saved));
        assertEquals(CallStatus.Responding, statusOf("Bobby"));
        assertEquals(CallStatus.Responding, statusOf("Lilly"));
    }

    @Test
    public void testAddingTwoRespondersOnUpdateAssignsBoth() {
        Incident created = dispatch.createIncident(newIncident("Warehouse fire"),sessionToken);

        dispatch.updateIncident(edited(created, "Warehouse fire", IncidentStatus.NEW, "Bobby", "Lilly"), sessionToken);

        List<Integer> saved = incidentService.getById(created.getId()).getAssignedResponders();
        assertEquals(idsOf("Bobby", "Lilly"), sorted(saved));
        assertEquals(CallStatus.Responding, statusOf("Bobby"));
        assertEquals(CallStatus.Responding, statusOf("Lilly"));
    }

    @Test
    public void testResolvingFreesEveryResponder() {
        Incident created = createWithResponders("Warehouse fire", "Bobby", "Lilly");

        dispatch.updateIncident(edited(created, "Warehouse fire", IncidentStatus.RESOLVED, "Bobby", "Lilly"), sessionToken);

        assertEquals(CallStatus.Available, statusOf("Bobby"));
        assertEquals(CallStatus.Available, statusOf("Lilly"));
    }

    @Test
    public void testOneBusyResponderRejectsTheWholeCreate() {
        createWithResponders("First fire", "Bobby");   // Bobby is now busy

        try {
            createWithResponders("Second fire", "Lilly", "Bobby");
            fail("Expected Bobby to be rejected as unavailable");
        } catch (FirstResponderUnavailableException expected) {
            // rejected
        }

        // Lilly is checked before Bobby, but nothing may have been changed.
        assertEquals(CallStatus.Available, statusOf("Lilly"));
        assertEquals(1, incidentService.getAll().size());
    }

    @Test
    public void testOneBusyResponderRejectsTheWholeUpdate() {
        createWithResponders("First fire", "Bobby");   // Bobby is busy
        Incident second = createWithResponders("Second fire", "Pan");

        try {
            dispatch.updateIncident(edited(second, "Second fire", IncidentStatus.NEW, "Pan", "Lilly", "Bobby"), sessionToken);
            fail("Expected Bobby to be rejected as unavailable");
        } catch (FirstResponderUnavailableException expected) {
            // rejected
        }

        assertEquals(CallStatus.Available, statusOf("Lilly"));
        List<Integer> saved = incidentService.getById(second.getId()).getAssignedResponders();
        assertEquals(idsOf("Pan"), sorted(saved));
    }

    // ---------- editing an incident that is already resolved ----------

    @Test
    public void testEditingResolvedIncidentKeepsResponderAvailable() {
        Incident created = createWithResponders("Warehouse fire", "Bobby");
        dispatch.updateIncident(edited(created, "Warehouse fire", IncidentStatus.RESOLVED, "Bobby"), sessionToken);

        dispatch.updateIncident(edited(created, "Warehouse fire (renamed)", IncidentStatus.RESOLVED, "Bobby"), sessionToken);

        assertEquals("Warehouse fire (renamed)", incidentService.getById(created.getId()).getTitle());
        assertEquals(CallStatus.Available, statusOf("Bobby"));
    }

    @Test
    public void testAddingResponderToResolvedIncidentDoesNotMakeThemBusy() {
        Incident created = dispatch.createIncident(newIncident("Warehouse fire"), sessionToken);
        dispatch.updateIncident(edited(created, "Warehouse fire", IncidentStatus.RESOLVED), sessionToken);

        dispatch.updateIncident(edited(created, "Warehouse fire", IncidentStatus.RESOLVED, "Lilly"), sessionToken);

        // Lilly is listed on the incident, but a resolved incident holds nobody.
        assertEquals(CallStatus.Available, statusOf("Lilly"));
    }

    @Test
    public void testEditingResolvedIncidentDoesNotFreeResponderBusyElsewhere() {
        Incident first = createWithResponders("First fire", "Bobby");
        dispatch.updateIncident(edited(first, "First fire", IncidentStatus.RESOLVED, "Bobby"), sessionToken);
        createWithResponders("Second fire", "Bobby");   // Bobby is busy on the second incident

        // Rename the resolved first incident. Bobby is still listed on it.
        dispatch.updateIncident(edited(first, "First fire (renamed)", IncidentStatus.RESOLVED, "Bobby"), sessionToken);

        assertEquals(CallStatus.Responding, statusOf("Bobby"));
    }

    @Test
    public void testRemovingResponderFromResolvedIncidentDoesNotFreeThemElsewhere() {
        Incident first = createWithResponders("First fire", "Bobby");
        dispatch.updateIncident(edited(first, "First fire", IncidentStatus.RESOLVED, "Bobby"), sessionToken);
        createWithResponders("Second fire", "Bobby");   // Bobby is busy on the second incident

        // Take Bobby off the resolved first incident.
        dispatch.updateIncident(edited(first, "First fire", IncidentStatus.RESOLVED), sessionToken);

        assertEquals(CallStatus.Responding, statusOf("Bobby"));
    }

    @Test
    public void testResolvingWhileAddingBusyResponderLeavesThemBusy() {
        createWithResponders("First fire", "Bobby");   // Bobby is busy
        Incident second = createWithResponders("Second fire", "Lilly");

        // Resolve the second incident and list Bobby on it. A resolved incident holds nobody.
        dispatch.updateIncident(edited(second, "Second fire", IncidentStatus.RESOLVED, "Lilly", "Bobby"), sessionToken);

        assertEquals(CallStatus.Responding, statusOf("Bobby"));   // still on the first incident
        assertEquals(CallStatus.Available, statusOf("Lilly"));    // freed by the resolve
    }
}
