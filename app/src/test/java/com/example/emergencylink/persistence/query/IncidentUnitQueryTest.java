package com.example.emergencylink.persistence.query;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.persistence.fake.StubIncidentRepository;

import java.util.List;

import org.junit.Before;
import org.junit.Test;

public class IncidentUnitQueryTest {

    private StubIncidentRepository repo;
    private int withUnit5;
    private int withUnit6;

    @Before
    public void setUp() {
        repo = new StubIncidentRepository();   // seeded with two incidents that have no unit
        withUnit5 = repo.add(incidentWithUnit("Five", 5)).getId();
        withUnit6 = repo.add(incidentWithUnit("Six", 6)).getId();
    }

    private static Incident incidentWithUnit(String title, int unitId) {
        Incident incident = new Incident(title, "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);
        incident.setAssignedUnitId(unitId);
        return incident;
    }

    @Test
    public void queryDefaultsToNoUnitFilter() {
        assertEquals(Incident.NO_UNIT, IncidentQuery.BuilderFactory().build().getAssignedUnitId());
    }

    @Test
    public void builderStoresTheUnit() {
        assertEquals(5, IncidentQuery.BuilderFactory().withAssignedUnit(5).build().getAssignedUnitId());
    }

    @Test
    public void negativeUnitIsRejected() {
        assertThrows(InvalidIncidentException.class,
                () -> IncidentQuery.BuilderFactory().withAssignedUnit(-1).build());
    }

    @Test
    public void stubFiltersByUnit() {
        List<Incident> found = repo.find(IncidentQuery.BuilderFactory().withAssignedUnit(5).build());

        assertEquals(1, found.size());
        assertEquals(withUnit5, found.get(0).getId());
    }

    @Test
    public void stubWithoutUnitFilterReturnsEverything() {
        assertEquals(4, repo.find(IncidentQuery.BuilderFactory().build()).size());
    }

    @Test
    public void stubReturnsNothingForAUnitWithNoIncidents() {
        assertEquals(0, repo.find(IncidentQuery.BuilderFactory().withAssignedUnit(99).build()).size());
    }
}