package com.example.emergencylink.integration.business.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.emergencylink.Exceptions.FirstResponderUnavailableException;
import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.Exceptions.UnitDoesNotExistException;
import com.example.emergencylink.business.services.DispatchService;
import com.example.emergencylink.business.services.HistoryService;
import com.example.emergencylink.business.services.IncidentService;
import com.example.emergencylink.business.services.UnitService;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.business.util.RealPasswordHasher;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.persistence.fake.StubHistoryRepo;
import com.example.emergencylink.persistence.real.AppDatabaseHelper;
import com.example.emergencylink.persistence.real.SQLCredentialRepository;
import com.example.emergencylink.persistence.real.SQLIncidentRepository;
import com.example.emergencylink.persistence.real.SQLUnitRegistrationRepository;
import com.example.emergencylink.persistence.real.SQLUserRepository;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.security.SecureRandom;
import java.time.Clock;

@RunWith(AndroidJUnit4.class)
public class DispatchServiceIntegrationTest {

    private AppDatabaseHelper dbHelper;
    private UserService userService;
    private IncidentService incidentService;
    private UnitService unitService;
    private DispatchService dispatch;
    private SessionToken token;
    private int engineId;    // fire unit with Bobby and Cory
    private int ladderId;    // fire unit with Dana
    private int medicId;     // EMT unit with Lilly

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        dbHelper = new AppDatabaseHelper(context, null);
        userService = new UserService(new SQLUserRepository(dbHelper),
                new RealPasswordHasher(new SecureRandom()), new SQLCredentialRepository(dbHelper));
        incidentService = new IncidentService(new SQLIncidentRepository(dbHelper), Clock.systemUTC());
        unitService = new UnitService(new SQLUnitRegistrationRepository(dbHelper));
        dispatch = new DispatchService(incidentService, userService, unitService,
                new HistoryService(new StubHistoryRepo()));
        token = new SessionToken(1, "test", "test", "Test", UserType.Dispatcher);

        int bobby = addResponder("Bobby", "bhill", IncidentType.FIRE);
        int cory = addResponder("Cory", "cory", IncidentType.FIRE);
        int dana = addResponder("Dana", "dana", IncidentType.FIRE);
        int lilly = addResponder("Lilly", "lsmith", IncidentType.EMT);
        engineId = addUnit("Engine 1", IncidentType.FIRE, bobby, cory);
        ladderId = addUnit("Ladder 1", IncidentType.FIRE, dana);
        medicId = addUnit("Medic 1", IncidentType.EMT, lilly);
    }

    @After
    public void tearDown() {
        dbHelper.close();
    }

    // ---------- helpers ----------

    private int addResponder(String first, String username, IncidentType type) {
        return userService.add(User.FirstResponder(first, "Test", username, CallStatus.Available, type)).getId();
    }

    private int addUnit(String name, IncidentType type, int... members) {
        Unit unit = new Unit(0, name, type, "Station");
        for (int id : members) unit.addAssignedResponder(id);
        return unitService.add(unit).getId();
    }

    private int idOf(String firstName) {
        for (User user : userService.getAll()) {
            if (user.getFirstName().equals(firstName)) return user.getId();
        }
        throw new AssertionError("No user named " + firstName);
    }

    private CallStatus statusOf(String firstName) {
        return userService.getById(idOf(firstName)).getCallStatus();
    }

    private Incident newIncident(String title, int unitId) {
        Incident incident = new Incident(title, "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);
        incident.setAssignedUnitId(unitId);
        return incident;
    }

    private Incident edited(Incident original, String title, IncidentStatus status, int unitId) {
        Incident copy = new Incident(original.getId(), title, original.getDescription(),
                original.getLocation(), status, original.getType(), original.getPriority());
        copy.setAssignedUnitId(unitId);
        return copy;
    }

    // ---------- create ----------

    @Test
    public void createdIncidentKeepsItsUnitAndMarksEveryMemberResponding() {
        Incident created = dispatch.createIncident(newIncident("Warehouse fire", engineId), token);

        assertEquals(engineId, incidentService.getById(created.getId()).getAssignedUnitId());
        assertEquals(CallStatus.Responding, statusOf("Bobby"));
        assertEquals(CallStatus.Responding, statusOf("Cory"));
        assertEquals(CallStatus.Available, statusOf("Dana"));   // a different unit
    }

    @Test
    public void incidentWithoutUnitHasNoUnitAndNobodyIsBusy() {
        Incident created = dispatch.createIncident(newIncident("Warehouse fire", Incident.NO_UNIT), token);

        assertEquals(Incident.NO_UNIT, incidentService.getById(created.getId()).getAssignedUnitId());
        assertEquals(CallStatus.Available, statusOf("Bobby"));
    }

    @Test
    public void aBusyUnitCannotBeAssignedToASecondIncident() {
        dispatch.createIncident(newIncident("First fire", engineId), token);

        assertThrows(FirstResponderUnavailableException.class,
                () -> dispatch.createIncident(newIncident("Second fire", engineId), token));
        assertEquals(1, incidentService.getAll().size());
    }

    @Test
    public void unknownUnitIsRejectedAndNothingIsSaved() {
        assertThrows(UnitDoesNotExistException.class,
                () -> dispatch.createIncident(newIncident("Fire", 9999), token));
        assertEquals(0, incidentService.getAll().size());
    }

    @Test
    public void aUnitOfTheWrongTypeIsRejected() {
        assertThrows(InvalidIncidentException.class,
                () -> dispatch.createIncident(newIncident("Fire", medicId), token));
        assertEquals(CallStatus.Available, statusOf("Lilly"));
    }

    // ---------- update ----------

    @Test
    public void assigningAUnitOnUpdateIsSavedAndMarksMembersResponding() {
        Incident created = dispatch.createIncident(newIncident("Fire", Incident.NO_UNIT), token);

        dispatch.updateIncident(edited(created, "Fire", IncidentStatus.NEW, ladderId), token);

        assertEquals(ladderId, incidentService.getById(created.getId()).getAssignedUnitId());
        assertEquals(CallStatus.Responding, statusOf("Dana"));
    }

    @Test
    public void swappingUnitsFreesTheOldOneAndTakesTheNewOne() {
        Incident created = dispatch.createIncident(newIncident("Fire", engineId), token);

        dispatch.updateIncident(edited(created, "Fire", IncidentStatus.NEW, ladderId), token);

        assertEquals(CallStatus.Available, statusOf("Bobby"));
        assertEquals(CallStatus.Available, statusOf("Cory"));
        assertEquals(CallStatus.Responding, statusOf("Dana"));
    }

    @Test
    public void removingTheUnitFreesItsMembers() {
        Incident created = dispatch.createIncident(newIncident("Fire", engineId), token);

        dispatch.updateIncident(edited(created, "Fire", IncidentStatus.NEW, Incident.NO_UNIT), token);

        assertEquals(Incident.NO_UNIT, incidentService.getById(created.getId()).getAssignedUnitId());
        assertEquals(CallStatus.Available, statusOf("Bobby"));
    }

    @Test
    public void resolvingFreesTheUnitAndReopeningTakesItAgain() {
        Incident created = dispatch.createIncident(newIncident("Fire", engineId), token);

        dispatch.updateIncident(edited(created, "Fire", IncidentStatus.RESOLVED, engineId), token);
        assertEquals(CallStatus.Available, statusOf("Bobby"));
        assertEquals(CallStatus.Available, statusOf("Cory"));

        dispatch.updateIncident(edited(created, "Fire", IncidentStatus.IN_PROGRESS, engineId), token);
        assertEquals(CallStatus.Responding, statusOf("Bobby"));
        assertEquals(CallStatus.Responding, statusOf("Cory"));
    }

    @Test
    public void reopeningFailsWhenTheUnitIsBusyElsewhere() {
        Incident first = dispatch.createIncident(newIncident("First fire", engineId), token);
        dispatch.updateIncident(edited(first, "First fire", IncidentStatus.RESOLVED, engineId), token);
        dispatch.createIncident(newIncident("Second fire", engineId), token);

        assertThrows(FirstResponderUnavailableException.class, () ->
                dispatch.updateIncident(edited(first, "First fire", IncidentStatus.IN_PROGRESS, engineId), token));
    }

    @Test
    public void rejectedUpdateLeavesTheIncidentAndBothUnitsUntouched() {
        Incident created = dispatch.createIncident(newIncident("Fire", engineId), token);

        assertThrows(InvalidIncidentException.class, () ->
                dispatch.updateIncident(edited(created, "", IncidentStatus.NEW, ladderId), token));   // blank title

        assertEquals(engineId, incidentService.getById(created.getId()).getAssignedUnitId());
        assertEquals(CallStatus.Responding, statusOf("Bobby"));
        assertEquals(CallStatus.Available, statusOf("Dana"));
    }

    // ---------- delete ----------

    @Test
    public void deletingFreesTheUnitAndKeepsTheUnitItself() {
        Incident created = dispatch.createIncident(newIncident("Fire", engineId), token);

        dispatch.deleteIncident(created.getId(), token);

        assertNull(incidentService.getById(created.getId()));
        assertEquals(CallStatus.Available, statusOf("Bobby"));
        assertNotNull(unitService.getById(engineId));   // deleting an incident never deletes its unit
    }

    // ---------- finding ----------

    @Test
    public void findsIncidentsThroughTheRespondersUnit() {
        Incident first = dispatch.createIncident(newIncident("First fire", engineId), token);
        dispatch.updateIncident(edited(first, "First fire", IncidentStatus.RESOLVED, engineId), token);
        dispatch.createIncident(newIncident("Second fire", engineId), token);
        dispatch.createIncident(newIncident("Other unit", ladderId), token);

        assertEquals(2, dispatch.findIncidentsByResponder(idOf("Cory"), null).size());
        assertEquals(1, dispatch.findIncidentsByResponder(idOf("Dana"), null).size());
        assertEquals(0, dispatch.findIncidentsByResponder(idOf("Lilly"), null).size());
    }
}