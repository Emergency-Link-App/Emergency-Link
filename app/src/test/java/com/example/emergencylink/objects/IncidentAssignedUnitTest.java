package com.example.emergencylink.objects;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

public class IncidentAssignedUnitTest {

    private static Incident sample() {
        return new Incident("Title", "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);
    }

    @Test
    public void everyConstructorStartsWithNoUnit() {
        assertEquals(Incident.NO_UNIT, new Incident().getAssignedUnitId());
        assertEquals(Incident.NO_UNIT, sample().getAssignedUnitId());
        assertEquals(Incident.NO_UNIT, new Incident(1, "T", "D", "L",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW).getAssignedUnitId());
    }

    @Test
    public void setterStoresTheUnitId() {
        Incident incident = sample();
        incident.setAssignedUnitId(7);
        assertEquals(7, incident.getAssignedUnitId());
    }

    @Test
    public void settingNoUnitRemovesTheUnit() {
        Incident incident = sample();
        incident.setAssignedUnitId(7);
        incident.setAssignedUnitId(Incident.NO_UNIT);
        assertEquals(Incident.NO_UNIT, incident.getAssignedUnitId());
    }

    @Test
    public void negativeUnitIdIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> sample().setAssignedUnitId(-1));
    }

    @Test
    public void copyConstructorCopiesTheUnit() {
        Incident original = sample();
        original.setAssignedUnitId(7);

        Incident copy = new Incident(original);
        original.setAssignedUnitId(9);

        assertEquals(7, copy.getAssignedUnitId());
    }
}