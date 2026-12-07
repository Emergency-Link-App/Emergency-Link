package com.example.emergencylink.integration.business.services;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.content.Context;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.emergencylink.Exceptions.IncidentDoesNotExistException;
import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.business.services.DispatchService;
import com.example.emergencylink.business.services.HistoryService;
import com.example.emergencylink.business.services.IncidentQueueService;
import com.example.emergencylink.business.services.IncidentService;
import com.example.emergencylink.business.services.UnitService;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.business.util.RealPasswordHasher;
import com.example.emergencylink.business.util.ResponseTimeEstimator;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentSortOption;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.persistence.fake.StubHistoryRepo;
import com.example.emergencylink.persistence.query.IncidentQuery;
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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@RunWith(AndroidJUnit4.class)
public class IncidentServiceIntegrationTest {

    private AppDatabaseHelper dbHelper;
    private UserService userService;
    private IncidentService incidentService;
    private UnitService unitService;
    private DispatchService dispatch;
    private Clock clock;
    private SessionToken token;
    private int engineId;
    private int medicId;


    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        clock = Clock.systemUTC();
        dbHelper = new AppDatabaseHelper(context, null);
        userService = new UserService(
                new SQLUserRepository(dbHelper),
               new RealPasswordHasher(new SecureRandom()),
                new SQLCredentialRepository(dbHelper));
        incidentService = new IncidentService(new SQLIncidentRepository(dbHelper),clock);
        HistoryService history = new HistoryService(new StubHistoryRepo());
        unitService = new UnitService(new SQLUnitRegistrationRepository(dbHelper));
        IncidentQueueService incidentQueueService = new IncidentQueueService(incidentService,userService,unitService, new ResponseTimeEstimator());
        dispatch = new DispatchService(incidentService, userService, unitService, history, incidentQueueService);
        token = new SessionToken(1, "phill","Peggy","Hill", UserType.Dispatcher);
        userService.add(User.FirstResponder("Bobby", "Hill", "bhill", CallStatus.Available, IncidentType.FIRE));
        userService.add(User.FirstResponder("Lilly", "Smith", "lsmith", CallStatus.Available, IncidentType.EMT));
        userService.add(User.Dispatcher("Peggy", "Hill", "phill"));
        engineId = addUnit("Engine 1", IncidentType.FIRE, idOf("Bobby"));
        medicId = addUnit("Medic 1", IncidentType.EMT, idOf("Lilly"));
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

    private int addUnit(String name, IncidentType type, int... members) {
        Unit unit = new Unit(0, name, type, "Station", CallStatus.Available);
        for (int id : members) unit.addAssignedResponder(id);
        return unitService.add(unit).getId();
    }

    private Incident edited(Incident original, String title, IncidentStatus status, int... unitIds) {
        Incident copy = new Incident(original.getId(), title, original.getDescription(),
                original.getLocation(), status, original.getType(), original.getPriority());
        for (int unitId : unitIds) copy.addAssignedUnit(unitId);
        return copy;
    }

    // Creates a FIRE incident assigned to the given unit.
    private Incident createWithUnit(String title, int unitId) {
        Incident incident = newIncident(title);
        incident.addAssignedUnit(unitId);
        return dispatch.createIncident(incident, token);
    }

    @Test
    public void testCreatedIncidentGetsAnId() {
        Incident created = dispatch.createIncident(newIncident("Warehouse fire"),token);

        assertTrue(created.getId() > 0);
    }

    @Test
    public void testCreatedIncidentIsSavedWithAllFields() {
        Incident created = dispatch.createIncident(new Incident(
                "Warehouse fire", "Smoke visible", "12 Main St",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW),token);

        Incident loaded = incidentService.getById(created.getId());

        assertEquals("Warehouse fire", loaded.getTitle());
        assertEquals("Smoke visible", loaded.getDescription());
        assertEquals("12 Main St", loaded.getLocation());
        assertEquals(IncidentStatus.NEW, loaded.getStatus());
        assertEquals(IncidentType.FIRE, loaded.getType());
        assertEquals(IncidentPriority.LOW, loaded.getPriority());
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
    public void testUpdatedFieldsAreSaved() {
        Incident created = dispatch.createIncident(newIncident("Warehouse fire"),token);

        dispatch.updateIncident(edited(created, "Warehouse fire (updated)", IncidentStatus.IN_PROGRESS),token);

        Incident loaded = incidentService.getById(created.getId());
        assertEquals("Warehouse fire (updated)", loaded.getTitle());
        assertEquals(IncidentStatus.IN_PROGRESS, loaded.getStatus());
    }

    @Test(expected = IncidentDoesNotExistException.class)
    public void testUpdatingUnknownIncidentThrows() {
        Incident ghost = new Incident(9999, "Ghost", "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);

        dispatch.updateIncident(ghost,token);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUpdatingNullIncidentThrows() {
        dispatch.updateIncident(null,token);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreatingNullIncidentThrows() {
        dispatch.createIncident(null,token);
    }

    @Test(expected = InvalidIncidentException.class)
    public void testCreatingWithBlankTitleIsRejected() {
        dispatch.createIncident(new Incident("", "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW),token);
    }

    @Test(expected = InvalidIncidentException.class)
    public void testCreatingWithBlankLocationIsRejected() {
        dispatch.createIncident(new Incident("Title", "Description", "",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW),token);
    }

    @Test(expected = InvalidIncidentException.class)
    public void testCreatingWithoutStatusIsRejected() {
        dispatch.createIncident(new Incident("Title", "Description", "Location",
                null, IncidentType.FIRE, IncidentPriority.LOW),token);
    }

    @Test(expected = InvalidIncidentException.class)
    public void testCreatingAsResolvedIsRejected() {
        dispatch.createIncident(new Incident("Title", "Description", "Location",
                IncidentStatus.RESOLVED, IncidentType.FIRE, IncidentPriority.LOW),token);
    }

    @Test(expected = InvalidIncidentException.class)
    public void testUpdatingToBlankTitleIsRejected() {
        Incident created = dispatch.createIncident(newIncident("Warehouse fire"),token);

        dispatch.updateIncident(edited(created, "", IncidentStatus.NEW),token);
    }

    @Test
    public void testRejectedUpdateLeavesStoredIncidentUnchanged() {
        Incident created = dispatch.createIncident(newIncident("Warehouse fire"),token);

        try {
            dispatch.updateIncident(edited(created, "", IncidentStatus.RESOLVED),token);
            fail("Expected the blank title to be rejected");
        } catch (InvalidIncidentException expected) {
            // rejected
        }

        Incident loaded = incidentService.getById(created.getId());
        assertEquals("Warehouse fire", loaded.getTitle());
        assertEquals(IncidentStatus.NEW, loaded.getStatus());
    }

    @Test
    public void testRejectedUpdateDoesNotMarkNewUnitMembersAsResponding() {
        Incident created = dispatch.createIncident(newIncident("Warehouse fire"),token);

        try {
            dispatch.updateIncident(edited(created, "", IncidentStatus.NEW, engineId),token);
            fail("Expected the blank title to be rejected");
        } catch (InvalidIncidentException expected) {
            // rejected
        }

        // Engine 1 was never actually assigned, so Bobby must still be available.
        assertEquals(CallStatus.Available, userService.getById(idOf("Bobby")).getCallStatus());
        assertTrue(incidentService.getById(created.getId()).getAssignedUnits().isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreatingIncidentThatAlreadyHasAnIdIsRejected() {
        dispatch.createIncident(new Incident(5, "Title", "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW), token);
    }

    @Test(expected = InvalidIncidentException.class)
    public void testCreatingWithoutTypeIsRejected() {
        dispatch.createIncident(new Incident("Title", "Description", "Location",
                IncidentStatus.NEW, null, IncidentPriority.LOW), token);
    }

    @Test(expected = InvalidIncidentException.class)
    public void testCreatingWithoutPriorityIsRejected() {
        dispatch.createIncident(new Incident("Title", "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, null), token);
    }

    @Test(expected = InvalidIncidentException.class)
    public void testCreatingWithNullDescriptionIsRejected() {
        dispatch.createIncident(new Incident("Title", null, "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW), token);
    }

    @Test(expected = InvalidIdException.class)
    public void testUpdatingWithInvalidIdThrows() {
        dispatch.updateIncident(new Incident(0, "Title", "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW),token);
    }

    // ===== find(): filtering and sorting =====

    // Creates an incident with the given fields. RESOLVED can't be created directly,
    // so those are created as NEW and then updated.
    private Incident createIncident(String title, IncidentType type,
                                    IncidentStatus status, IncidentPriority priority) {
        Incident created = dispatch.createIncident(
                new Incident(title, "Description", "Location",
                        IncidentStatus.NEW, type, priority), token);
        if (status != IncidentStatus.NEW) {
            dispatch.updateIncident(edited(created, title, status),token);
        }
        return created;
    }

    // Creation order (so ids ascend): echo, Bravo, delta, Alpha, Charlie.
    // Titles are deliberately not in alphabetical or id order, and mix upper/lower case.
    private void seedIncidents() {
        createIncident("echo",    IncidentType.FIRE,   IncidentStatus.NEW,         IncidentPriority.LOW);
        createIncident("Bravo",   IncidentType.EMT,    IncidentStatus.IN_PROGRESS, IncidentPriority.CRITICAL);
        createIncident("delta",   IncidentType.POLICE, IncidentStatus.RESOLVED,    IncidentPriority.HIGH);
        createIncident("Alpha",   IncidentType.FIRE,   IncidentStatus.NEW,         IncidentPriority.HIGH);
        createIncident("Charlie", IncidentType.EMT,    IncidentStatus.IN_PROGRESS, IncidentPriority.MEDIUM);
    }

    private ArrayList<String> titles(ArrayList<Incident> incidents) {
        ArrayList<String> titles = new ArrayList<>();
        for (Incident incident : incidents) {
            titles.add(incident.getTitle());
        }
        return titles;
    }

    private ArrayList<IncidentPriority> priorities(ArrayList<Incident> incidents) {
        ArrayList<IncidentPriority> priorities = new ArrayList<>();
        for (Incident incident : incidents) {
            priorities.add(incident.getPriority());
        }
        return priorities;
    }

    // Filters are checked with OLDEST_FIRST so the expected order is predictable.
    private ArrayList<String> findTitles(IncidentType type, IncidentStatus status, IncidentPriority priority) {
        return titles(incidentService.find(type, status, priority, IncidentSortOption.OLDEST_FIRST));
    }

    // ----- filters -----

    @Test
    public void testFindWithNoFiltersReturnsAllIncidents() {
        seedIncidents();

        assertEquals(Arrays.asList("echo", "Bravo", "delta", "Alpha", "Charlie"),
                findTitles(null, null, null));
    }

    @Test
    public void testFindOnEmptyRepositoryReturnsEmptyList() {
        assertTrue(incidentService.find(null, null, null, null).isEmpty());
    }

    @Test
    public void testFindFiltersByType() {
        seedIncidents();

        assertEquals(Arrays.asList("echo", "Alpha"), findTitles(IncidentType.FIRE, null, null));
        assertEquals(Arrays.asList("Bravo", "Charlie"), findTitles(IncidentType.EMT, null, null));
        assertEquals(Arrays.asList("delta"), findTitles(IncidentType.POLICE, null, null));
    }

    @Test
    public void testFindFiltersByStatus() {
        seedIncidents();

        assertEquals(Arrays.asList("echo", "Alpha"), findTitles(null, IncidentStatus.NEW, null));
        assertEquals(Arrays.asList("Bravo", "Charlie"), findTitles(null, IncidentStatus.IN_PROGRESS, null));
        assertEquals(Arrays.asList("delta"), findTitles(null, IncidentStatus.RESOLVED, null));
    }

    @Test
    public void testFindFiltersByPriority() {
        seedIncidents();

        assertEquals(Arrays.asList("echo"), findTitles(null, null, IncidentPriority.LOW));
        assertEquals(Arrays.asList("Charlie"), findTitles(null, null, IncidentPriority.MEDIUM));
        assertEquals(Arrays.asList("delta", "Alpha"), findTitles(null, null, IncidentPriority.HIGH));
        assertEquals(Arrays.asList("Bravo"), findTitles(null, null, IncidentPriority.CRITICAL));
    }

    @Test
    public void testFindCombinesFiltersWithAnd() {
        seedIncidents();

        // FIRE and HIGH -> only Alpha (echo is FIRE but LOW, delta is HIGH but POLICE)
        assertEquals(Arrays.asList("Alpha"),
                findTitles(IncidentType.FIRE, null, IncidentPriority.HIGH));

        // EMT and IN_PROGRESS and CRITICAL -> only Bravo
        assertEquals(Arrays.asList("Bravo"),
                findTitles(IncidentType.EMT, IncidentStatus.IN_PROGRESS, IncidentPriority.CRITICAL));
    }

    @Test
    public void testFindWithNoMatchesReturnsEmptyList() {
        seedIncidents();

        // The only POLICE incident is resolved, so POLICE + NEW matches nothing.
        assertTrue(findTitles(IncidentType.POLICE, IncidentStatus.NEW, null).isEmpty());
    }

    @Test
    public void testFindReturnsIncidentsWithTheirFields() {
        Incident created = createIncident("Alpha", IncidentType.FIRE,
                IncidentStatus.NEW, IncidentPriority.HIGH);

        ArrayList<Incident> results = incidentService.find(IncidentType.FIRE, null, null, null);

        assertEquals(1, results.size());
        assertEquals(created.getId(), results.get(0).getId());
        assertEquals(IncidentPriority.HIGH, results.get(0).getPriority());
    }

    // ----- sorting -----

    @Test
    public void testSortPriorityHighFirstUsesNewestAsTiebreaker() {
        seedIncidents();

        // CRITICAL, then the two HIGH (Alpha is newer than delta), then MEDIUM, then LOW.
        assertEquals(Arrays.asList("Bravo", "Alpha", "delta", "Charlie", "echo"),
                titles(incidentService.find(null, null, null, IncidentSortOption.PRIORITY_HIGH_FIRST)));
    }

    @Test
    public void testSortPriorityLowFirst() {
        seedIncidents();

        // Compared by priority only: the order of the two HIGH incidents isn't specified.
        assertEquals(Arrays.asList(IncidentPriority.LOW, IncidentPriority.MEDIUM,
                        IncidentPriority.HIGH, IncidentPriority.HIGH, IncidentPriority.CRITICAL),
                priorities(incidentService.find(null, null, null, IncidentSortOption.PRIORITY_LOW_FIRST)));
    }

    @Test
    public void testSortNewestFirst() {
        seedIncidents();

        assertEquals(Arrays.asList("Charlie", "Alpha", "delta", "Bravo", "echo"),
                titles(incidentService.find(null, null, null, IncidentSortOption.NEWEST_FIRST)));
    }

    @Test
    public void testSortOldestFirst() {
        seedIncidents();

        assertEquals(Arrays.asList("echo", "Bravo", "delta", "Alpha", "Charlie"),
                titles(incidentService.find(null, null, null, IncidentSortOption.OLDEST_FIRST)));
    }

    @Test
    public void testSortStatusNewFirst() {
        seedIncidents();

        // NEW, then IN_PROGRESS, then RESOLVED; each group by priority then newest.
        assertEquals(Arrays.asList("Alpha", "echo", "Bravo", "Charlie", "delta"),
                titles(incidentService.find(null, null, null, IncidentSortOption.STATUS_NEW_FIRST)));
    }

    @Test
    public void testSortStatusInProgressFirst() {
        seedIncidents();

        // IN_PROGRESS, then the rest in enum order (NEW, RESOLVED).
        assertEquals(Arrays.asList("Bravo", "Charlie", "Alpha", "echo", "delta"),
                titles(incidentService.find(null, null, null, IncidentSortOption.STATUS_IN_PROGRESS_FIRST)));
    }

    @Test
    public void testSortStatusResolvedFirst() {
        seedIncidents();

        // RESOLVED, then the rest in enum order (NEW, IN_PROGRESS).
        assertEquals(Arrays.asList("delta", "Alpha", "echo", "Bravo", "Charlie"),
                titles(incidentService.find(null, null, null, IncidentSortOption.STATUS_RESOLVED_FIRST)));
    }

    @Test
    public void testSortTitleIgnoresCase() {
        seedIncidents();

        // "delta" and "echo" are lowercase but must sort alongside the capitalised titles.
        assertEquals(Arrays.asList("Alpha", "Bravo", "Charlie", "delta", "echo"),
                titles(incidentService.find(null, null, null, IncidentSortOption.TITLE)));
    }

    @Test
    public void testNullSortFallsBackToPriorityHighFirst() {
        seedIncidents();

        assertEquals(Arrays.asList("Bravo", "Alpha", "delta", "Charlie", "echo"),
                titles(incidentService.find(null, null, null, null)));
    }

    @Test
    public void testFilterAndSortWorkTogether() {
        seedIncidents();

        // FIRE incidents only (echo, Alpha), newest first.
        assertEquals(Arrays.asList("Alpha", "echo"),
                titles(incidentService.find(IncidentType.FIRE, null, null, IncidentSortOption.NEWEST_FIRST)));
    }

    @Test
    public void testFindDoesNotChangeStoredIncidents() {
        seedIncidents();
        ArrayList<String> before = titles(incidentService.getAll());

        incidentService.find(null, null, null, IncidentSortOption.TITLE);

        assertEquals(before, titles(incidentService.getAll()));
    }

    @Test(expected = IllegalStateException.class)
    public void testDeletingResolvedIncidentIsRejected() {
        Incident created = dispatch.createIncident(newIncident("Warehouse fire"), token);
        dispatch.updateIncident(edited(created, "Warehouse fire", IncidentStatus.RESOLVED),token);

        dispatch.deleteIncident(created.getId(), token);
    }

    @Test(expected = IncidentDoesNotExistException.class)
    public void testDeletingUnknownIncidentThrows() {
        dispatch.deleteIncident(9999, token);
    }

    @Test(expected = InvalidIdException.class)
    public void testDeletingWithInvalidIdThrows() {
        dispatch.deleteIncident(0, token);
    }

    @Test
    public void testDeletingTheSameIncidentTwiceThrows() {
        Incident created = dispatch.createIncident(newIncident("Warehouse fire"), token);
        dispatch.deleteIncident(created.getId(), token);

        try {
            dispatch.deleteIncident(created.getId(), token);
            fail("Expected the second delete to fail");
        } catch (IncidentDoesNotExistException expected) {
            // already gone
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDeletingWithNullTokenThrows() {
        Incident created = dispatch.createIncident(newIncident("Warehouse fire"), token);

        dispatch.deleteIncident(created.getId(), null);
    }

    private Incident createDetailed(String title, String description, String location,
                                    IncidentType type, IncidentPriority priority) {
        return dispatch.createIncident(new Incident(title, description, location,
                IncidentStatus.NEW, type, priority), token);
    }

    private ArrayList<String> sortedTitles(ArrayList<Incident> incidents) {
        ArrayList<String> result = titles(incidents);
        Collections.sort(result);
        return result;
    }

    private ArrayList<Incident> search(String title, String description, String location,
                                       IncidentStatus status, IncidentType type, IncidentPriority priority,
                                       Integer limit, IncidentSortOption sort) {
        IncidentQuery query = IncidentQuery.BuilderFactory()
                .withId(Incident.NEW_ID)
                .withTitle(title).withDescription(description).withLocation(location)
                .withStatus(status).withType(type).withPriority(priority)
                .withLimit(limit).withSort(sort)
                .build();
        return new ArrayList<>(incidentService.findIncidents(query));
    }

    private void seedDetailedIncidents() {
        createDetailed("Warehouse fire", "Heavy smoke", "12 Main St", IncidentType.FIRE, IncidentPriority.HIGH);
        createDetailed("Car crash", "Two vehicles", "5 Oak Ave", IncidentType.POLICE, IncidentPriority.LOW);
        Incident chest = createDetailed("Chest pain", "Elderly patient", "9 Elm Rd",
                IncidentType.EMT, IncidentPriority.HIGH);
        dispatch.updateIncident(edited(chest, "Chest pain", IncidentStatus.IN_PROGRESS),token);
    }

    @Test
    public void testFindIncidentsWithNoFiltersReturnsAll() {
        seedDetailedIncidents();

        assertEquals(Arrays.asList("Car crash", "Chest pain", "Warehouse fire"),
                sortedTitles(search(null, null, null, null, null, null, null, null)));
    }

    @Test
    public void testFindIncidentsByIdReturnsThatIncident() {
        Incident created = createDetailed("Warehouse fire", "Heavy smoke", "12 Main St",
                IncidentType.FIRE, IncidentPriority.HIGH);
        createDetailed("Car crash", "Two vehicles", "5 Oak Ave", IncidentType.POLICE, IncidentPriority.LOW);

        ArrayList<Incident> result = new ArrayList<>(incidentService.findIncidents(
                IncidentQuery.BuilderFactory().withId(created.getId()).build()));

        assertEquals(1, result.size());
        assertEquals(created.getId(), result.get(0).getId());
    }

    @Test
    public void testFindIncidentsByTitle() {
        seedDetailedIncidents();
        assertEquals(Arrays.asList("Car crash"),
                sortedTitles(search("Car crash", null, null, null, null, null, null, null)));
    }

    @Test
    public void testFindIncidentsByDescription() {
        seedDetailedIncidents();
        assertEquals(Arrays.asList("Chest pain"),
                sortedTitles(search(null, "Elderly patient", null, null, null, null, null, null)));
    }

    @Test
    public void testFindIncidentsByLocation() {
        seedDetailedIncidents();
        assertEquals(Arrays.asList("Warehouse fire"),
                sortedTitles(search(null, null, "12 Main St", null, null, null, null, null)));
    }

    @Test
    public void testFindIncidentsByStatus() {
        seedDetailedIncidents();
        assertEquals(Arrays.asList("Chest pain"),
                sortedTitles(search(null, null, null, IncidentStatus.IN_PROGRESS, null, null, null, null)));
    }

    @Test
    public void testFindIncidentsByTypeAndPriorityCombine() {
        seedDetailedIncidents();
        assertEquals(Arrays.asList("Chest pain"),
                sortedTitles(search(null, null, null, null, IncidentType.EMT, IncidentPriority.HIGH, null, null)));
    }

    @Test
    public void testFindIncidentsWithNoMatchesReturnsEmptyList() {
        seedDetailedIncidents();
        assertTrue(search("No such incident", null, null, null, null, null, null, null).isEmpty());
    }

    @Test
    public void testFindIncidentsRespectsLimit() {
        seedDetailedIncidents();
        assertEquals(2, search(null, null, null, null, null, null, 2, null).size());
    }

    @Test
    public void testFindIncidentsLimitAppliesAfterSort() {
        seedIncidents();   // creation order: echo, Bravo, delta, Alpha, Charlie

        assertEquals(Arrays.asList("Charlie", "Alpha"),
                titles(search(null, null, null, null, null, null, 2, IncidentSortOption.NEWEST_FIRST)));
    }

    @Test(expected = InvalidIncidentException.class)
    public void testFindIncidentsWithZeroLimitIsRejected() {
        search(null, null, null, null, null, null, 0, null);
    }

    @Test(expected = InvalidIncidentException.class)
    public void testFindIncidentsWithBlankTitleIsRejected() {
        search("", null, null, null, null, null, null, null);
    }

    @Test(expected = InvalidIncidentException.class)
    public void testFindIncidentsWithNegativeIdIsRejected() {
        incidentService.findIncidents(IncidentQuery.BuilderFactory().withId(-1).build());
    }
    @Test
    public void testFindIncidentsByAssignedUnit() {
        createWithUnit("Engine fire", engineId);
        dispatch.createIncident(newIncident("Unassigned"), token);

        ArrayList<Incident> result = new ArrayList<>(incidentService.findIncidents(
                IncidentQuery.BuilderFactory().withAssignedUnit(engineId).build()));

        assertEquals(Arrays.asList("Engine fire"), titles(result));
    }

    @Test
    public void testCreatedIncidentKeepsAssignedUnits() {
        Incident created = createWithUnit("Warehouse fire", engineId);

        assertEquals(List.of(engineId), incidentService.getById(created.getId()).getAssignedUnits());
    }

    @Test
    public void testGetAllKeepsEachIncidentsOwnUnits() {
        createWithUnit("First", engineId);
        dispatch.createIncident(newIncident("Second"), token);   // no unit

        for (Incident incident : incidentService.getAll()) {
            List<Integer> expected = incident.getTitle().equals("First") ? List.of(engineId) : List.of();
            assertEquals(expected, incident.getAssignedUnits());
        }
    }
}
