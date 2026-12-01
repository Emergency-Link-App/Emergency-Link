package com.example.emergencylink.business.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentStatus;

import org.junit.Before;
import org.junit.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class ResponseTimeEstimatorTest {

    private static final Duration THIRTY = Duration.ofMinutes(30);
    private ResponseTimeEstimator estimator;

    @Before
    public void setUp() {
        estimator = new ResponseTimeEstimator();
    }

    // ---------- estimateWait ----------

    @Test
    public void noRespondersAtAllGivesNoEstimate() {
        assertNull(estimator.estimateWait(0, 0, 0, THIRTY));
    }

    @Test
    public void freeRespondersTakeTheFirstIncidentsNow() {
        // 2 free responders: positions 0 and 1 are served immediately.
        assertEquals(Duration.ZERO, estimator.estimateWait(0, 2, 3, THIRTY));
        assertEquals(Duration.ZERO, estimator.estimateWait(1, 2, 3, THIRTY));
    }

    @Test
    public void firstIncidentWithoutFreeRespondersWaitsOneRound() {
        // Everyone is busy: the first incident waits for one round to finish.
        assertEquals(THIRTY, estimator.estimateWait(0, 0, 2, THIRTY));
    }

    @Test
    public void incidentsAfterTheFreeRespondersWaitInRounds() {
        // 1 free of 2 total: index 0 now, indexes 1-2 wait one round, index 3 waits two.
        assertEquals(Duration.ZERO, estimator.estimateWait(0, 1, 2, THIRTY));
        assertEquals(THIRTY, estimator.estimateWait(1, 1, 2, THIRTY));
        assertEquals(THIRTY, estimator.estimateWait(2, 1, 2, THIRTY));
        assertEquals(Duration.ofMinutes(60), estimator.estimateWait(3, 1, 2, THIRTY));
    }

    // ---------- averageHandlingTime ----------

    @Test
    public void noHistoryUsesTheDefault() {
        assertEquals(THIRTY, estimator.averageHandlingTime(new ArrayList<>()));
    }

    @Test
    public void averagesResolvedIncidents() {
        List<Incident> list = new ArrayList<>();
        list.add(resolved(10));
        list.add(resolved(20));
        assertEquals(Duration.ofMinutes(15), estimator.averageHandlingTime(list));
    }

    @Test
    public void ignoresIncidentsThatAreNotResolved() {
        Incident open = resolved(100);
        open.setStatus(firstStatusOtherThanResolved());
        List<Incident> list = new ArrayList<>();
        list.add(open);
        list.add(resolved(10));
        assertEquals(Duration.ofMinutes(10), estimator.averageHandlingTime(list));
    }

    @Test
    public void ignoresZeroAndNegativeDurationsAndMissingTimes() {
        List<Incident> list = new ArrayList<>();
        list.add(resolved(0));                     // zero length
        list.add(resolved(-5));                    // updated before created
        Incident noTimes = new Incident();
        noTimes.setStatus(IncidentStatus.RESOLVED); // no created/updated at all
        list.add(noTimes);
        // Nothing usable, so it falls back to the default.
        assertEquals(THIRTY, estimator.averageHandlingTime(list));
    }

    // ---------- helpers ----------

    /** A resolved incident that took the given number of minutes. */
    private static Incident resolved(long minutes) {
        Incident incident = new Incident();
        incident.setStatus(IncidentStatus.RESOLVED);
        Instant created = Instant.parse("2026-01-01T00:00:00Z");
        incident.setCreated(created);
        incident.setUpdated(created.plus(Duration.ofMinutes(minutes)));
        return incident;
    }

    private static IncidentStatus firstStatusOtherThanResolved() {
        for (IncidentStatus s : IncidentStatus.values()) {
            if (s != IncidentStatus.RESOLVED) return s;
        }
        throw new IllegalStateException("No status other than RESOLVED");
    }
}