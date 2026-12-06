package com.example.emergencylink.persistence.real;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.persistence.query.IncidentQuery;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@RunWith(AndroidJUnit4.class)
public class SQLIncidentRepositoryUnitTest {

    private AppDatabaseHelper dbHelper;
    private SQLIncidentRepository repo;
    private SQLUnitRegistrationRepository units;
    private int unitId;        // ids are handed out in this order, so unitId < otherUnitId < thirdUnitId
    private int otherUnitId;
    private int thirdUnitId;

    @Before
    public void setUp() {
        dbHelper = new AppDatabaseHelper(ApplicationProvider.getApplicationContext(), null);
        repo = new SQLIncidentRepository(dbHelper);
        units = new SQLUnitRegistrationRepository(dbHelper);
        unitId = units.add(new Unit(0, "Engine 1", IncidentType.FIRE, "Station 1", CallStatus.Available)).getId();
        otherUnitId = units.add(new Unit(0, "Medic 2", IncidentType.EMT, "Station 2", CallStatus.Available)).getId();
        thirdUnitId = units.add(new Unit(0, "Ladder 3", IncidentType.FIRE, "Station 3", CallStatus.Available)).getId();
    }

    @After
    public void tearDown() {
        dbHelper.close();
    }

    /** Builds an unsaved incident holding the given units (none if no ids are given). */
    private Incident newIncident(String title, int... unitIds) {
        Incident incident = new Incident(title, "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);
        for (int id : unitIds) incident.addAssignedUnit(id);
        return incident;
    }

    @Test
    public void incidentWithoutUnitsComesBackWithNone() {
        int id = repo.add(newIncident("No unit")).getId();

        assertTrue(repo.getById(id).getAssignedUnits().isEmpty());
    }

    @Test
    public void incidentWithOneUnitComesBackWithIt() {
        int id = repo.add(newIncident("One unit", unitId)).getId();

        assertEquals(Arrays.asList(unitId), repo.getById(id).getAssignedUnits());
    }

    @Test
    public void incidentWithSeveralUnitsComesBackWithAllOfThem() {
        int id = repo.add(newIncident("Many units", unitId, otherUnitId, thirdUnitId)).getId();

        assertEquals(Arrays.asList(unitId, otherUnitId, thirdUnitId), repo.getById(id).getAssignedUnits());
    }

    @Test
    public void getAllKeepsEachIncidentsOwnUnits() {
        repo.add(newIncident("First", unitId, otherUnitId));
        repo.add(newIncident("Second", thirdUnitId));
        repo.add(newIncident("Third"));

        for (Incident incident : repo.getAll()) {
            switch (incident.getTitle()) {
                case "First":  assertEquals(Arrays.asList(unitId, otherUnitId), incident.getAssignedUnits()); break;
                case "Second": assertEquals(Arrays.asList(thirdUnitId), incident.getAssignedUnits()); break;
                default:       assertTrue(incident.getAssignedUnits().isEmpty());
            }
        }
    }

    @Test
    public void updateCanAssignChangeAndRemoveUnits() {
        Incident saved = repo.add(newIncident("Fire"));

        saved.addAssignedUnit(unitId);
        repo.update(saved);
        assertEquals(Arrays.asList(unitId), repo.getById(saved.getId()).getAssignedUnits());

        saved.replaceAssignedUnits(Arrays.asList(otherUnitId, thirdUnitId));
        repo.update(saved);
        assertEquals(Arrays.asList(otherUnitId, thirdUnitId), repo.getById(saved.getId()).getAssignedUnits());

        saved.replaceAssignedUnits(null);
        repo.update(saved);
        assertTrue(repo.getById(saved.getId()).getAssignedUnits().isEmpty());
    }

    @Test
    public void findFiltersByUnitAndReturnsEveryIncidentThatIncludesIt() {
        int onlyMine = repo.add(newIncident("Mine", unitId)).getId();
        int shared = repo.add(newIncident("Shared", unitId, otherUnitId)).getId();
        repo.add(newIncident("Theirs", otherUnitId));
        repo.add(newIncident("Nobody's"));

        List<Incident> found = repo.find(IncidentQuery.BuilderFactory().withAssignedUnit(unitId).build());

        List<Integer> ids = new ArrayList<>();
        for (Incident incident : found) ids.add(incident.getId());
        assertEquals(2, ids.size());
        assertTrue(ids.contains(onlyMine));
        assertTrue(ids.contains(shared));
    }

    @Test
    public void addingWithAnUnknownUnitSavesNothingAndReturnsNull() {
        // One good unit and one that does not exist: the whole add is rolled back.
        assertNull(repo.add(newIncident("Ghost unit", unitId, 9999)));

        assertEquals(0, repo.getAll().size());
    }

    @Test
    public void addingWithKnownUnitsReturnsTheIncident() {
        assertNotNull(repo.add(newIncident("Real units", unitId, otherUnitId)));
    }

    @Test
    public void updatingWithAnUnknownUnitReturnsNullAndKeepsTheOldUnits() {
        Incident saved = repo.add(newIncident("Fire", unitId));

        saved.addAssignedUnit(9999);

        assertNull(repo.update(saved));
        assertEquals(Arrays.asList(unitId), repo.getById(saved.getId()).getAssignedUnits());
    }

    @Test
    public void deletingAnIncidentKeepsItsUnits() {
        int id = repo.add(newIncident("Fire", unitId, otherUnitId)).getId();

        assertTrue(repo.delete(id));

        assertNull(repo.getById(id));
        assertNotNull(units.getById(unitId));
        assertNotNull(units.getById(otherUnitId));
        assertTrue(repo.find(IncidentQuery.BuilderFactory().withAssignedUnit(unitId).build()).isEmpty());
    }
}