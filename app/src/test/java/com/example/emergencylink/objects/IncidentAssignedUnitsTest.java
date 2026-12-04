package com.example.emergencylink.objects;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class IncidentAssignedUnitsTest {

    private static Incident sample() {
        return new Incident("Title", "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);
    }

    @Test
    public void everyConstructorStartsWithNoUnits() {
        assertTrue(new Incident().getAssignedUnits().isEmpty());
        assertTrue(sample().getAssignedUnits().isEmpty());
        assertTrue(new Incident(1, "T", "D", "L",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW).getAssignedUnits().isEmpty());
    }

    @Test
    public void addStoresTheUnitId() {
        Incident incident = sample();
        incident.addAssignedUnit(7);

        assertEquals(Arrays.asList(7), incident.getAssignedUnits());
    }

    @Test
    public void severalUnitsAreKeptInTheOrderTheyWereAdded() {
        Incident incident = sample();
        incident.addAssignedUnit(9);
        incident.addAssignedUnit(3);
        incident.addAssignedUnit(5);

        assertEquals(Arrays.asList(9, 3, 5), incident.getAssignedUnits());
    }

    @Test
    public void addingTheSameUnitTwiceKeepsOneCopy() {
        Incident incident = sample();
        incident.addAssignedUnit(7);
        incident.addAssignedUnit(7);

        assertEquals(Arrays.asList(7), incident.getAssignedUnits());
    }

    @Test
    public void unitIdBelowOneIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> sample().addAssignedUnit(0));
        assertThrows(IllegalArgumentException.class, () -> sample().addAssignedUnit(Incident.NO_UNIT));
        assertThrows(IllegalArgumentException.class, () -> sample().addAssignedUnit(-1));
    }

    @Test
    public void removeTakesOutOnlyThatUnit() {
        Incident incident = sample();
        incident.addAssignedUnit(7);
        incident.addAssignedUnit(8);

        incident.removeAssignedUnit(7);

        assertEquals(Arrays.asList(8), incident.getAssignedUnits());
    }

    @Test
    public void removingAUnitThatIsNotAssignedDoesNothing() {
        Incident incident = sample();
        incident.addAssignedUnit(7);

        incident.removeAssignedUnit(99);

        assertEquals(Arrays.asList(7), incident.getAssignedUnits());
    }

    @Test
    public void removingTheLastUnitLeavesNoUnits() {
        Incident incident = sample();
        incident.addAssignedUnit(7);

        incident.removeAssignedUnit(7);

        assertTrue(incident.getAssignedUnits().isEmpty());
    }

    @Test
    public void replaceSwapsEveryUnit() {
        Incident incident = sample();
        incident.addAssignedUnit(7);

        incident.replaceAssignedUnits(Arrays.asList(1, 2));

        assertEquals(Arrays.asList(1, 2), incident.getAssignedUnits());
    }

    @Test
    public void replaceWithNullClearsTheUnits() {
        Incident incident = sample();
        incident.addAssignedUnit(7);

        incident.replaceAssignedUnits(null);

        assertTrue(incident.getAssignedUnits().isEmpty());
    }

    @Test
    public void replaceCopiesTheGivenList() {
        Incident incident = sample();
        List<Integer> source = new ArrayList<>(Arrays.asList(1, 2));

        incident.replaceAssignedUnits(source);
        source.add(3);

        assertEquals(Arrays.asList(1, 2), incident.getAssignedUnits());
    }

    @Test
    public void changingTheReturnedListDoesNotChangeTheIncident() {
        Incident incident = sample();
        incident.addAssignedUnit(7);

        ArrayList<Integer> returned = incident.getAssignedUnits();
        returned.add(99);

        assertNotSame(returned, incident.getAssignedUnits());
        assertEquals(Arrays.asList(7), incident.getAssignedUnits());
    }

    @Test
    public void copyConstructorCopiesAllUnitsAndStaysIndependent() {
        Incident original = sample();
        original.addAssignedUnit(7);
        original.addAssignedUnit(8);

        Incident copy = new Incident(original);
        original.addAssignedUnit(9);
        original.removeAssignedUnit(7);

        assertEquals(Arrays.asList(7, 8), copy.getAssignedUnits());
    }
}