package com.example.emergencylink.objects;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.HashSet;
import java.util.Set;
//Safety net for IncidentPriorityTest for queue
public class IncidentPriorityTest {

    @Test
    public void levelsAreAllDifferent() {
        // Two priorities with the same level would tie in the queue.
        Set<Integer> levels = new HashSet<>();
        for (IncidentPriority p : IncidentPriority.values()) {
            levels.add(p.getLevel());
        }
        assertEquals(IncidentPriority.values().length, levels.size());
    }

    @Test
    public void levelsGoUpFromLowToCritical() {
        assertTrue(IncidentPriority.LOW.getLevel() < IncidentPriority.MEDIUM.getLevel());
        assertTrue(IncidentPriority.MEDIUM.getLevel() < IncidentPriority.HIGH.getLevel());
        assertTrue(IncidentPriority.HIGH.getLevel() < IncidentPriority.CRITICAL.getLevel());
    }

    @Test
    public void levelsStartAboveZeroSoAMissingPriorityRanksLowest() {
        // The queue ranks a null priority as 0, so every real level must be above that.
        for (IncidentPriority p : IncidentPriority.values()) {
            assertTrue(p.getLevel() > 0);
        }
    }
}