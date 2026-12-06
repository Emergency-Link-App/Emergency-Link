package com.example.emergencylink.integration.business.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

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
import java.util.Arrays;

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
        Unit unit = new Unit(0, name, type, "Station", CallStatus.Available);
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

    /** Builds an unsaved fire incident holding the given units (none if no ids are given). */
    private Incident newIncident(String title, int... unitIds) {
        Incident incident = new Incident(title, "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);
        for (int unitId : unitIds) incident.addAssignedUnit(unitId);
        return incident;
    }

    /** An edited copy of an incident (same id) holding exactly the given units. */
    private Incident edited(Incident original, String title, IncidentStatus status, int... unitIds) {
        Incident copy = new Incident(original.getId(), title, original.getDescription(),
                original.getLocation(), status, original.getType(), original.getPriority());
        for (int unitId : unitIds) copy.addAssignedUnit(unitId);
        return copy;
    }

    private java.util.List<Integer> unitsOf(Incident incident) {
        return incidentService.getById(incident.getId()).getAssignedUnits();
    }

    // ---------- create ----------

    @Test
    public void createdIncidentKeepsItsUnitAndMarksEveryMemberResponding() {
        Incident created = dispatch.createIncident(newIncident("Warehouse fire", engineId), token);

        assertEquals(Arrays.asList(engineId), unitsOf(created));
        assertEquals(CallStatus.Responding, statusOf("Bobby"));
        assertEquals(CallStatus.Responding, statusOf("Cory"));
        assertEquals(CallStatus.Available, statusOf("Dana"));   // a different unit
    }

    @Test
    public void createdIncidentWithSeveralUnitsMarksEveryMemberOfEveryUnitResponding() {
        Incident created = dispatch.createIncident(newIncident("Warehouse fire", engineId, ladderId), token);

        assertEquals(Arrays.asList(engineId, ladderId), unitsOf(created));
        assertEquals(CallStatus.Responding, statusOf("Bobby"));
        assertEquals(CallStatus.Responding, statusOf("Cory"));
        assertEquals(CallStatus.Responding, statusOf("Dana"));
        assertEquals(CallStatus.Available, statusOf("Lilly"));   // not on the incident
    }

    @Test
    public void incidentWithoutUnitsHasNoUnitsAndNobodyIsBusy() {
        Incident created = dispatch.createIncident(newIncident("Warehouse fire"), token);

        assertTrue(unitsOf(created).isEmpty());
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
    public void oneBusyUnitAmongSeveralRejectsEverythingAndSavesNothing() {
        dispatch.createIncident(newIncident("First fire", engineId), token);

        assertThrows(FirstResponderUnavailableException.class,
                () -> dispatch.createIncident(newIncident("Second fire", ladderId, engineId), token));

        assertEquals(1, incidentService.getAll().size());
        assertEquals(CallStatus.Available, statusOf("Dana"));   // the free unit was not taken either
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
        Incident created = dispatch.createIncident(newIncident("Fire"), token);

        dispatch.updateIncident(edited(created, "Fire", IncidentStatus.NEW, ladderId), token);

        assertEquals(Arrays.asList(ladderId), unitsOf(created));
        assertEquals(CallStatus.Responding, statusOf("Dana"));
    }

    @Test
    public void addingASecondUnitKeepsTheFirstBusyAndTakesTheNewOne() {
        Incident created = dispatch.createIncident(newIncident("Fire", engineId), token);

        dispatch.updateIncident(edited(created, "Fire", IncidentStatus.NEW, engineId, ladderId), token);

        assertEquals(Arrays.asList(engineId, ladderId), unitsOf(created));
        assertEquals(CallStatus.Responding, statusOf("Bobby"));
        assertEquals(CallStatus.Responding, statusOf("Dana"));
    }

    @Test
    public void removingOneOfTwoUnitsFreesOnlyThatUnit() {
        Incident created = dispatch.createIncident(newIncident("Fire", engineId, ladderId), token);

        dispatch.updateIncident(edited(created, "Fire", IncidentStatus.NEW, engineId), token);

        assertEquals(Arrays.asList(engineId), unitsOf(created));
        assertEquals(CallStatus.Responding, statusOf("Bobby"));   // still on the incident
        assertEquals(CallStatus.Available, statusOf("Dana"));     // released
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
    public void removingEveryUnitFreesEveryMember() {
        Incident created = dispatch.createIncident(newIncident("Fire", engineId, ladderId), token);

        dispatch.updateIncident(edited(created, "Fire", IncidentStatus.NEW), token);

        assertTrue(unitsOf(created).isEmpty());
        assertEquals(CallStatus.Available, statusOf("Bobby"));
        assertEquals(CallStatus.Available, statusOf("Dana"));
    }

    @Test
    public void resolvingFreesEveryUnitAndReopeningTakesThemAgain() {
        Incident created = dispatch.createIncident(newIncident("Fire", engineId, ladderId), token);

        dispatch.updateIncident(edited(created, "Fire", IncidentStatus.RESOLVED, engineId, ladderId), token);
        assertEquals(CallStatus.Available, statusOf("Bobby"));
        assertEquals(CallStatus.Available, statusOf("Cory"));
        assertEquals(CallStatus.Available, statusOf("Dana"));

        dispatch.updateIncident(edited(created, "Fire", IncidentStatus.IN_PROGRESS, engineId, ladderId), token);
        assertEquals(CallStatus.Responding, statusOf("Bobby"));
        assertEquals(CallStatus.Responding, statusOf("Cory"));
        assertEquals(CallStatus.Responding, statusOf("Dana"));
    }

    @Test
    public void reopeningFailsWhenOneOfTheUnitsIsBusyElsewhere() {
        Incident first = dispatch.createIncident(newIncident("First fire", engineId, ladderId), token);
        dispatch.updateIncident(edited(first, "First fire", IncidentStatus.RESOLVED, engineId, ladderId), token);
        dispatch.createIncident(newIncident("Second fire", ladderId), token);   // ladder is busy again

        assertThrows(FirstResponderUnavailableException.class, () ->
                dispatch.updateIncident(edited(first, "First fire", IncidentStatus.IN_PROGRESS, engineId, ladderId), token));

        assertEquals(IncidentStatus.RESOLVED, incidentService.getById(first.getId()).getStatus());
        assertEquals(CallStatus.Available, statusOf("Bobby"));   // the free unit was not taken either
    }

    @Test
    public void rejectedUpdateLeavesTheIncidentAndBothUnitsUntouched() {
        Incident created = dispatch.createIncident(newIncident("Fire", engineId), token);

        assertThrows(InvalidIncidentException.class, () ->
                dispatch.updateIncident(edited(created, "", IncidentStatus.NEW, ladderId), token));   // blank title

        assertEquals(Arrays.asList(engineId), unitsOf(created));
        assertEquals(CallStatus.Responding, statusOf("Bobby"));
        assertEquals(CallStatus.Available, statusOf("Dana"));
    }

    // ---------- delete ----------

    @Test
    public void deletingFreesEveryUnitAndKeepsTheUnitsThemselves() {
        Incident created = dispatch.createIncident(newIncident("Fire", engineId, ladderId), token);

        dispatch.deleteIncident(created.getId(), token);

        assertNull(incidentService.getById(created.getId()));
        assertEquals(CallStatus.Available, statusOf("Bobby"));
        assertEquals(CallStatus.Available, statusOf("Dana"));
        assertNotNull(unitService.getById(engineId));   // deleting an incident never deletes its units
        assertNotNull(unitService.getById(ladderId));
    }

    // ---------- finding ----------

    @Test
    public void findsIncidentsThroughTheRespondersUnit() {
        Incident first = dispatch.createIncident(newIncident("First fire", engineId), token);
        dispatch.updateIncident(edited(first, "First fire", IncidentStatus.RESOLVED, engineId), token);
        dispatch.createIncident(newIncident("Second fire", engineId, ladderId), token);

        assertEquals(2, dispatch.findIncidentsByResponder(idOf("Cory"), null).size());
        assertEquals(1, dispatch.findIncidentsByResponder(idOf("Dana"), null).size());   // via the second incident
        assertEquals(0, dispatch.findIncidentsByResponder(idOf("Lilly"), null).size());
    }
}