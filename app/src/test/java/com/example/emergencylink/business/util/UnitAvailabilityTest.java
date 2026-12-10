package com.example.emergencylink.business.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.Unit;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class UnitAvailabilityTest {

    private Unit unitOf(int unitId, int... memberIds) {
        Unit unit = new Unit(unitId, "Engine " + unitId, IncidentType.FIRE, "Station", CallStatus.Available);
        for (int id : memberIds) unit.addAssignedResponder(id);
        return unit;
    }

    private Incident holding(IncidentStatus status, int... unitIds) {
        Incident incident = new Incident("T", "D", "L", status, IncidentType.FIRE, IncidentPriority.HIGH);
        for (int id : unitIds) incident.addAssignedUnit(id);
        return incident;
    }

    private static IncidentStatus open() {
        for (IncidentStatus s : IncidentStatus.values()) {
            if (s != IncidentStatus.RESOLVED) return s;
        }
        throw new IllegalStateException("No status other than RESOLVED");
    }

    @Test
    public void unitWithoutRespondersHasNoRespondersAndIsNotAvailable() {
        assertFalse(UnitAvailability.hasResponders(unitOf(1)));
        assertFalse(UnitAvailability.isAvailable(unitOf(1), new ArrayList<Incident>()));
    }

    @Test
    public void unitWithRespondersAndNoIncidentsIsAvailable() {
        assertTrue(UnitAvailability.isAvailable(unitOf(1, 10, 11), new ArrayList<Incident>()));
    }

    @Test
    public void unitHeldByAnOpenIncidentIsNotAvailable() {
        assertFalse(UnitAvailability.isAvailable(unitOf(1, 10), List.of(holding(open(), 1))));
    }

    @Test
    public void unitHeldOnlyByAResolvedIncidentIsAvailable() {
        assertTrue(UnitAvailability.isAvailable(unitOf(1, 10),
                List.of(holding(IncidentStatus.RESOLVED, 1))));
    }

    @Test
    public void anotherUnitBeingHeldDoesNotAffectThisOne() {
        assertTrue(UnitAvailability.isAvailable(unitOf(1, 10), List.of(holding(open(), 2))));
    }

    @Test
    public void busyUnitIdsCollectsUnitsOfOpenIncidentsOnly() {
        Set<Integer> busy = UnitAvailability.busyUnitIds(List.of(
                holding(open(), 1, 2),
                holding(IncidentStatus.RESOLVED, 3),
                holding(open(), 4)));
        assertEquals(Set.of(1, 2, 4), busy);
    }

    @Test
    public void busyUnitIdsOfNullIsEmpty() {
        assertTrue(UnitAvailability.busyUnitIds(null).isEmpty());
    }
}
