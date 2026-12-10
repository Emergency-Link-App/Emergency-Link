package com.example.emergencylink.business.services;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.emergencylink.business.util.QueueListener;
import com.example.emergencylink.business.util.ResponseTimeEstimator;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.QueueEntry;
import com.example.emergencylink.objects.Unit;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
public class IncidentQueueServiceTest {
    private static final Instant T0 = Instant.parse("2026-01-01T00:00:00Z");

    private IncidentService incidentService;
    private UnitService unitService;
    private IncidentQueueService queue;

    @Before
    public void setUp() {
        incidentService = mock(IncidentService.class);
        unitService = mock(UnitService.class);
        when(unitService.getAll()).thenReturn(new ArrayList<>());
        queue = new IncidentQueueService(incidentService, unitService, new ResponseTimeEstimator());
    }

    // ===============================================
    // ORDER
    // ===============================================

    @Test
    public void higherPriorityComesFirst() {
        queue.onIncidentAdded(incident(1, IncidentPriority.LOW, T0));
        queue.onIncidentAdded(incident(2, IncidentPriority.CRITICAL, T0));
        queue.onIncidentAdded(incident(3, IncidentPriority.MEDIUM, T0));

        assertEquals(List.of(2, 3, 1), ids(queue.getQueue()));
    }

    @Test
    public void samePriorityOldestFirst() {
        queue.onIncidentAdded(incident(1, IncidentPriority.HIGH, T0.plusSeconds(60)));
        queue.onIncidentAdded(incident(2, IncidentPriority.HIGH, T0));

        assertEquals(List.of(2, 1), ids(queue.getQueue()));
    }

    @Test
    public void tiesAreBrokenByLowestId() {
        queue.onIncidentAdded(incident(5, IncidentPriority.HIGH, null));
        queue.onIncidentAdded(incident(2, IncidentPriority.HIGH, null));

        assertEquals(List.of(2, 5), ids(queue.getQueue()));
    }

    @Test
    public void positionsStartAtOneAndGoUp() {
        queue.onIncidentAdded(incident(1, IncidentPriority.LOW, T0));
        queue.onIncidentAdded(incident(2, IncidentPriority.HIGH, T0));

        LinkedList<QueueEntry> entries = queue.getQueue();
        assertEquals(1, entries.get(0).getPosition());
        assertEquals(2, entries.get(1).getPosition());
    }

    // ===============================================
    // WHO BELONGS IN THE QUEUE
    // ===============================================

    @Test
    public void resolvedIncidentIsNotQueued() {
        Incident resolved = incident(1, IncidentPriority.HIGH, T0);
        resolved.setStatus(IncidentStatus.RESOLVED);
        queue.onIncidentAdded(resolved);

        assertTrue(queue.getQueue().isEmpty());
    }

    @Test
    public void incidentWithAUnitIsNotQueued() {
        Incident assigned = incident(1, IncidentPriority.HIGH, T0);
        assigned.addAssignedUnit(7);
        queue.onIncidentAdded(assigned);

        assertTrue(queue.getQueue().isEmpty());
    }

    @Test
    public void resolvingAQueuedIncidentRemovesIt() {
        Incident incident = incident(1, IncidentPriority.HIGH, T0);
        queue.onIncidentAdded(incident);

        incident.setStatus(IncidentStatus.RESOLVED);
        queue.onIncidentUpdated(incident);

        assertTrue(queue.getQueue().isEmpty());
    }

    @Test
    public void reopeningAResolvedIncidentPutsItBack() {
        Incident incident = incident(1, IncidentPriority.HIGH, T0);
        incident.setStatus(IncidentStatus.RESOLVED);
        queue.onIncidentAdded(incident);

        incident.setStatus(firstOpenStatus());
        queue.onIncidentUpdated(incident);

        assertEquals(List.of(1), ids(queue.getQueue()));
    }

    @Test
    public void assigningAUnitRemovesItAndRemovingItBringsItBack() {
        Incident incident = incident(1, IncidentPriority.HIGH, T0);
        queue.onIncidentAdded(incident);

        incident.addAssignedUnit(7);
        queue.onIncidentUpdated(incident);
        assertTrue(queue.getQueue().isEmpty());

        incident.removeAssignedUnit(7);
        queue.onIncidentUpdated(incident);
        assertEquals(List.of(1), ids(queue.getQueue()));
    }

    @Test
    public void changingPriorityMovesTheIncident() {
        Incident low = incident(1, IncidentPriority.LOW, T0);
        Incident medium = incident(2, IncidentPriority.MEDIUM, T0);
        queue.onIncidentAdded(low);
        queue.onIncidentAdded(medium);
        assertEquals(List.of(2, 1), ids(queue.getQueue()));

        low.setPriority(IncidentPriority.CRITICAL);
        queue.onIncidentUpdated(low);

        assertEquals(List.of(1, 2), ids(queue.getQueue()));
    }

    @Test
    public void updatingAnIncidentDoesNotDuplicateIt() {
        Incident incident = incident(1, IncidentPriority.HIGH, T0);
        queue.onIncidentAdded(incident);

        incident.setTitle("Changed");
        queue.onIncidentUpdated(incident);

        assertEquals(1, queue.getQueue().size());
        assertEquals("Changed", queue.getQueue().getFirst().getIncident().getTitle());
    }

    @Test
    public void deletingRemovesTheIncident() {
        queue.onIncidentAdded(incident(1, IncidentPriority.HIGH, T0));
        queue.onIncidentAdded(incident(2, IncidentPriority.LOW, T0));

        queue.onIncidentDeleted(1);

        assertEquals(List.of(2), ids(queue.getQueue()));
    }

    // ===============================================
    // COPIES (nobody outside can change the queue)
    // ===============================================

    @Test
    public void changingTheOriginalAfterAddingDoesNotChangeTheQueue() {
        Incident incident = incident(1, IncidentPriority.HIGH, T0);
        incident.setTitle("Original");
        queue.onIncidentAdded(incident);

        incident.setTitle("Changed outside");

        assertEquals("Original", queue.getQueue().getFirst().getIncident().getTitle());
    }

    @Test
    public void changingAnIncidentTakenFromAnEntryDoesNotChangeTheQueue() {
        Incident incident = incident(1, IncidentPriority.HIGH, T0);
        incident.setTitle("Original");
        queue.onIncidentAdded(incident);

        queue.getQueue().getFirst().getIncident().setTitle("Changed outside");

        assertEquals("Original", queue.getQueue().getFirst().getIncident().getTitle());
    }

    // ===============================================
    // STARTING, STOPPING, REBUILDING
    // ===============================================

    @Test
    public void startRegistersAsIncidentObserver() {
        queue.start();

        verify(incidentService).addObserver(queue);
    }

    @Test
    public void stopUnregistersAndEmptiesTheQueue() {
        queue.onIncidentAdded(incident(1, IncidentPriority.HIGH, T0));

        queue.stop();

        verify(incidentService).removeObserver(queue);
        assertTrue(queue.getQueue().isEmpty());
    }

    @Test
    public void startLoadsOnlyOpenUnassignedIncidents() {
        Incident open = incident(1, IncidentPriority.LOW, T0);
        Incident resolved = incident(2, IncidentPriority.HIGH, T0);
        resolved.setStatus(IncidentStatus.RESOLVED);
        Incident assigned = incident(3, IncidentPriority.HIGH, T0);
        assigned.addAssignedUnit(7);
        ArrayList<Incident> all = new ArrayList<>(List.of(open, resolved, assigned));
        when(incidentService.getAll()).thenReturn(all);

        queue.start();

        assertEquals(List.of(1), ids(queue.getQueue()));
    }

    // ===============================================
    // ESTIMATES
    // ===============================================

    @Test
    public void noRespondersMeansNoEstimate() {
        queue.onIncidentAdded(incident(1, IncidentPriority.HIGH, T0));

        assertNull(queue.getQueue().getFirst().getEstimatedWait());
    }

    @Test
    public void aUnitHeldOnlyByAResolvedIncidentIsFree() {
        when(unitService.getAll()).thenReturn(new ArrayList<>(List.of(unitWith(1, 101))));
        Incident done = incident(50, IncidentPriority.HIGH, T0);
        done.addAssignedUnit(1);
        done.setStatus(IncidentStatus.RESOLVED);
        when(incidentService.getAll()).thenReturn(new ArrayList<>(List.of(done)));

        queue.onIncidentAdded(incident(1, IncidentPriority.HIGH, T0));

        assertEquals(Duration.ZERO, queue.getQueue().getFirst().getEstimatedWait());
    }

    @Test
    public void estimatesFollowUnitAvailability() {
        // Two units can respond; the second is held by an open incident, so only the first is free.
        // Nothing is resolved, so the average is the 30-minute default.
        when(unitService.getAll()).thenReturn(new ArrayList<>(List.of(unitWith(1, 101), unitWith(2, 102))));
        Incident holding = incident(50, IncidentPriority.HIGH, T0);
        holding.addAssignedUnit(2);
        when(incidentService.getAll()).thenReturn(new ArrayList<>(List.of(holding)));

        queue.onIncidentAdded(incident(1, IncidentPriority.CRITICAL, T0));
        queue.onIncidentAdded(incident(2, IncidentPriority.HIGH, T0));
        queue.onIncidentAdded(incident(3, IncidentPriority.LOW, T0));

        LinkedList<QueueEntry> entries = queue.getQueue();
        assertEquals(Duration.ZERO, entries.get(0).getEstimatedWait());
        assertEquals(Duration.ofMinutes(30), entries.get(1).getEstimatedWait());
        assertEquals(Duration.ofMinutes(30), entries.get(2).getEstimatedWait());
    }

    // ===============================================
    // SUBSCRIBING
    // ===============================================
    @Test
    public void subscribingSendsTheCurrentQueueImmediately() {
        queue.onIncidentAdded(incident(1, IncidentPriority.HIGH, T0));
        Recorder recorder = new Recorder();

        queue.subscribe(recorder);

        assertEquals(1, recorder.received.size());
        assertEquals(List.of(1), ids(recorder.last()));
    }

    @Test
    public void subscribersAreToldWhenTheQueueChanges() {
        Recorder recorder = new Recorder();
        queue.subscribe(recorder);              // 1st call: the empty queue

        queue.onIncidentAdded(incident(1, IncidentPriority.HIGH, T0));
        queue.onIncidentDeleted(1);

        assertEquals(3, recorder.received.size());
        assertEquals(List.of(1), ids(recorder.received.get(1)));
        assertTrue(recorder.last().isEmpty());
    }

    @Test
    public void subscribersAreNotToldWhenNothingChanged() {
        Recorder recorder = new Recorder();
        queue.subscribe(recorder);

        Incident resolved = incident(1, IncidentPriority.HIGH, T0);
        resolved.setStatus(IncidentStatus.RESOLVED);
        queue.onIncidentAdded(resolved);        // does not qualify
        queue.onIncidentDeleted(99);            // not in the queue

        assertEquals(1, recorder.received.size());   // only the first, immediate call
    }

    @Test
    public void unsubscribedListenerHearsNothingMore() {
        Recorder recorder = new Recorder();
        queue.subscribe(recorder);
        queue.unsubscribe(recorder);

        queue.onIncidentAdded(incident(1, IncidentPriority.HIGH, T0));

        assertEquals(1, recorder.received.size());
    }

    @Test
    public void subscribingTheSameListenerTwiceOnlyCountsOnce() {
        Recorder recorder = new Recorder();
        queue.subscribe(recorder);
        queue.subscribe(recorder);

        queue.onIncidentAdded(incident(1, IncidentPriority.HIGH, T0));

        assertEquals(2, recorder.received.size());   // immediate call + one change
    }

    @Test
    public void eachListenerGetsItsOwnList() {
        Recorder a = new Recorder();
        Recorder b = new Recorder();
        queue.subscribe(a);
        queue.subscribe(b);
        queue.onIncidentAdded(incident(1, IncidentPriority.HIGH, T0));

        a.last().clear();   // one listener messes with its list

        assertEquals(1, b.last().size());
    }

    // ===============================================
    // INCIDENTS OUTSIDE THE QUEUE
    // ===============================================

    @Test
    public void releasingAUnitElsewhereRefreshesSubscribersWhenSomethingIsWaiting() {
        queue.onIncidentAdded(incident(1, IncidentPriority.HIGH, T0));
        Recorder recorder = new Recorder();
        queue.subscribe(recorder);

        // An incident that never was in the queue is resolved, freeing its unit.
        Incident other = incident(2, IncidentPriority.HIGH, T0);
        other.addAssignedUnit(7);
        other.setStatus(IncidentStatus.RESOLVED);
        queue.onIncidentUpdated(other);

        assertEquals(2, recorder.received.size());   // immediate call + the refresh
    }

    @Test
    public void incidentOutsideTheQueueWithEmptyQueueDoesNotPublish() {
        Recorder recorder = new Recorder();
        queue.subscribe(recorder);

        Incident other = incident(2, IncidentPriority.HIGH, T0);
        other.addAssignedUnit(7);
        queue.onIncidentUpdated(other);

        assertEquals(1, recorder.received.size());
    }

    @Test
    public void nextForSkipsTheExcludedIncident() {
        queue.onIncidentAdded(incident(1, IncidentPriority.CRITICAL, T0));
        queue.onIncidentAdded(incident(2, IncidentPriority.LOW, T0));
        IncidentType type = IncidentType.values()[0];

        assertEquals(1, queue.nextFor(type).getId());
        assertEquals(2, queue.nextFor(type, 1).getId());
    }

    // ===============================================
    // HELPERS
    // ===============================================

    /** Collects every queue a listener is sent. */
    private static class Recorder implements QueueListener {
        final List<LinkedList<QueueEntry>> received = new ArrayList<>();

        @Override
        public void onQueueChanged(LinkedList<QueueEntry> q) {
            received.add(q);
        }

        LinkedList<QueueEntry> last() {
            return received.get(received.size() - 1);
        }
    }

    private static Incident incident(int id, IncidentPriority priority, Instant created) {
        Incident i = new Incident("Title", "Description", "Location",
                firstOpenStatus(), IncidentType.values()[0], priority);
        i.setId(id);
        i.setCreated(created);
        return i;
    }

    private static List<Integer> ids(LinkedList<QueueEntry> entries) {
        List<Integer> ids = new ArrayList<>();
        for (QueueEntry e : entries) ids.add(e.getIncident().getId());
        return ids;
    }

    private static IncidentStatus firstOpenStatus() {
        for (IncidentStatus s : IncidentStatus.values()) {
            if (s != IncidentStatus.RESOLVED) return s;
        }
        throw new IllegalStateException("No status other than RESOLVED");
    }

    private static Unit unitWith(int id, int responderId) {
        Unit unit = new Unit(id, "Unit " + id, IncidentType.FIRE, "Station", CallStatus.Available);
        unit.addAssignedResponder(responderId);
        return unit;
    }

    @Test
    public void incidentStaysOutOfTheQueueUntilEveryUnitIsRemoved() {
        Incident incident = incident(1, IncidentPriority.HIGH, T0);
        queue.onIncidentAdded(incident);

        incident.addAssignedUnit(7);
        incident.addAssignedUnit(8);
        queue.onIncidentUpdated(incident);
        assertTrue(queue.getQueue().isEmpty());

        incident.removeAssignedUnit(7);              // one unit is still assigned
        queue.onIncidentUpdated(incident);
        assertTrue(queue.getQueue().isEmpty());

        incident.removeAssignedUnit(8);              // none left
        queue.onIncidentUpdated(incident);
        assertEquals(List.of(1), ids(queue.getQueue()));
    }
}