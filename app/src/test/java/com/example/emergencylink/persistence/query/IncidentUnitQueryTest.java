package com.example.emergencylink.persistence.query;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.persistence.fake.StubIncidentRepository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.Before;
import org.junit.Test;

public class IncidentUnitQueryTest {

    private StubIncidentRepository repo;
    private int withUnit5;
    private int withUnit6;

    @Before
    public void setUp() {
        repo = new StubIncidentRepository();   // seeded with two incidents; none of them uses units 5, 6 or 99
        withUnit5 = repo.add(incidentWithUnits("Five", 5)).getId();
        withUnit6 = repo.add(incidentWithUnits("Six", 6)).getId();
    }

    /** Builds an unsaved incident holding the given units. */
    private static Incident incidentWithUnits(String title, int... unitIds) {
        Incident incident = new Incident(title, "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);
        for (int unitId : unitIds) incident.addAssignedUnit(unitId);
        return incident;
    }

    private static List<Integer> idsOf(List<Incident> incidents) {
        List<Integer> ids = new ArrayList<>();
        for (Incident incident : incidents) ids.add(incident.getId());
        return ids;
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
    public void stubFindsAnIncidentThroughAnyOfItsUnits() {
        int both = repo.add(incidentWithUnits("Both", 5, 6)).getId();

        Set<Integer> viaFive = new HashSet<>(idsOf(repo.find(IncidentQuery.BuilderFactory().withAssignedUnit(5).build())));
        Set<Integer> viaSix = new HashSet<>(idsOf(repo.find(IncidentQuery.BuilderFactory().withAssignedUnit(6).build())));

        assertEquals(Set.of(withUnit5, both), viaFive);
        assertEquals(Set.of(withUnit6, both), viaSix);
    }

    @Test
    public void stubDoesNotMatchAnIncidentWhoseUnitsAreAllDifferent() {
        repo.add(incidentWithUnits("Seven and eight", 7, 8));

        assertEquals(2, repo.find(IncidentQuery.BuilderFactory().withAssignedUnit(5).build()).size() + 1);
        assertEquals(0, repo.find(IncidentQuery.BuilderFactory().withAssignedUnit(9).build()).size());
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