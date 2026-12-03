package com.example.emergencylink.persistence.real;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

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

import java.util.List;

@RunWith(AndroidJUnit4.class)
public class SQLIncidentRepositoryUnitTest {

    private AppDatabaseHelper dbHelper;
    private SQLIncidentRepository repo;
    private int unitId;
    private int otherUnitId;

    @Before
    public void setUp() {
        dbHelper = new AppDatabaseHelper(ApplicationProvider.getApplicationContext(), null);
        repo = new SQLIncidentRepository(dbHelper);
        SQLUnitRegistrationRepository units = new SQLUnitRegistrationRepository(dbHelper);
        unitId = units.add(new Unit(0, "Engine 1", IncidentType.FIRE, "Station 1")).getId();
        otherUnitId = units.add(new Unit(0, "Medic 2", IncidentType.EMT, "Station 2")).getId();
    }

    @After
    public void tearDown() {
        dbHelper.close();
    }

    private Incident newIncident(String title, int unit) {
        Incident incident = new Incident(title, "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);
        incident.setAssignedUnitId(unit);
        return incident;
    }

    @Test
    public void incidentWithoutUnitComesBackWithNoUnit() {
        int id = repo.add(newIncident("No unit", Incident.NO_UNIT)).getId();

        assertEquals(Incident.NO_UNIT, repo.getById(id).getAssignedUnitId());
    }

    @Test
    public void incidentWithUnitComesBackWithItsUnit() {
        int id = repo.add(newIncident("With unit", unitId)).getId();

        assertEquals(unitId, repo.getById(id).getAssignedUnitId());
    }

    @Test
    public void getAllKeepsEachIncidentsOwnUnit() {
        repo.add(newIncident("First", unitId));
        repo.add(newIncident("Second", otherUnitId));
        repo.add(newIncident("Third", Incident.NO_UNIT));

        for (Incident incident : repo.getAll()) {
            switch (incident.getTitle()) {
                case "First":  assertEquals(unitId, incident.getAssignedUnitId()); break;
                case "Second": assertEquals(otherUnitId, incident.getAssignedUnitId()); break;
                default:       assertEquals(Incident.NO_UNIT, incident.getAssignedUnitId());
            }
        }
    }

    @Test
    public void updateCanAssignAndThenRemoveAUnit() {
        Incident saved = repo.add(newIncident("Fire", Incident.NO_UNIT));

        saved.setAssignedUnitId(unitId);
        repo.update(saved);
        assertEquals(unitId, repo.getById(saved.getId()).getAssignedUnitId());

        saved.setAssignedUnitId(Incident.NO_UNIT);
        repo.update(saved);
        assertEquals(Incident.NO_UNIT, repo.getById(saved.getId()).getAssignedUnitId());
    }

    @Test
    public void findFiltersByUnit() {
        int mine = repo.add(newIncident("Mine", unitId)).getId();
        repo.add(newIncident("Theirs", otherUnitId));
        repo.add(newIncident("Nobody's", Incident.NO_UNIT));

        List<Incident> found = repo.find(IncidentQuery.BuilderFactory().withAssignedUnit(unitId).build());

        assertEquals(1, found.size());
        assertEquals(mine, found.get(0).getId());
    }

    @Test
    public void addingWithAnUnknownUnitSavesNothingAndReturnsNull() {
        assertNull(repo.add(newIncident("Ghost unit", 9999)));

        assertEquals(0, repo.getAll().size());
    }

    @Test
    public void addingWithAKnownUnitReturnsTheIncident() {
        assertNotNull(repo.add(newIncident("Real unit", unitId)));
    }
}