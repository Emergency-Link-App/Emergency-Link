package com.example.emergencylink.business.services;

import com.example.emergencylink.business.util.IncidentObserver;
import com.example.emergencylink.business.util.QueueListener;
import com.example.emergencylink.business.util.ResponseTimeEstimator;
import com.example.emergencylink.business.util.UnitAvailability;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.QueueEntry;
import com.example.emergencylink.objects.Unit;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Keeps an in-memory queue of open incidents that have no unit yet, most urgent first,
 * and tells subscribers whenever it changes. Each queued incident comes with an estimated wait
 * for a unit to become free. Unit availability is derived from incidents, so watching incidents
 * is enough to keep both the queue and its estimates current.
 */
public class IncidentQueueService implements IncidentObserver {
    /**
     * Queue order: higher priority first, then the oldest incident first (so nothing waits
     * forever), then the lowest id so the order is always the same.
     */
    private static final Comparator<Incident> ORDER = (a, b) -> {
        // 1. Higher priority comes first.
        int byPriority = Integer.compare(rank(b.getPriority()), rank(a.getPriority()));
        if (byPriority != 0) return byPriority;

        // 2. Same priority: the one created earlier comes first.
        if (a.getCreated() != null && b.getCreated() != null) {
            int byAge = a.getCreated().compareTo(b.getCreated());
            if (byAge != 0) return byAge;
        }

        // 3. Still tied: the lower id comes first.
        return Integer.compare(a.getId(), b.getId());
    };
    private final IncidentService incidentService;
    private final LinkedList<Incident> queue = new LinkedList<>();
    private final List<QueueListener> listeners = new CopyOnWriteArrayList<>();
    private final ResponseTimeEstimator estimator;
    private final UnitService unitService;
    public IncidentQueueService(IncidentService incidentService,
                                UnitService unitService, ResponseTimeEstimator estimator) {
        this.incidentService = incidentService;
        this.unitService = unitService;
        this.estimator = estimator;
    }

    /**
     * Subscribes to queue changes.
     * @param listener the listener to add;
     */
    public void subscribe(QueueListener listener) {
        if (listener == null || listeners.contains(listener)) return;
        listeners.add(listener);
        listener.onQueueChanged(getQueue());
    }

    /**
     * Stops a listener from receiving updates.
     * @param listener the listener to remove
     */
    public void unsubscribe(QueueListener listener) {
        listeners.remove(listener);
    }

    /**
     * Returns the queue in order, each entry with its position and estimated wait.
     * @return a new linked list, most urgent first; the UI just displays it in order
     */
    public LinkedList<QueueEntry> getQueue() {
        //Copying the waiting incidents
        List<Incident> waiting;
        synchronized (queue) {
            waiting = new ArrayList<>(queue);
        }

        //Gathering the numbers the estimate needs.
        List<Incident> incidents = incidentService.getAll();
        Set<Integer> busy = UnitAvailability.busyUnitIds(incidents);
        int total = 0;       // units that have first responders
        int available = 0;   // of those, units not held by an open incident
        for (Unit unit : unitService.getAll()) {
            if (UnitAvailability.hasResponders(unit)) {
                total++;
                if (UnitAvailability.isAvailable(unit, busy)) available++;
            }
        }
        Duration average = estimator.averageHandlingTime(incidents);

        //Building one entry per waiting incident, in queue order.
        LinkedList<QueueEntry> result = new LinkedList<>();
        int index = 0;
        for (Incident incident : waiting) {
            result.add(new QueueEntry(incident, index + 1, estimator.estimateWait(index, available, total, average)));
            index++;
        }
        return result;
    }

    /**
     * Starts the service: subscribes to incident changes, then builds the queue
     * from the database.
     */
    public void start() {
        // Subscribe first, so a change that happens while we build is not missed.
        incidentService.addObserver(this);
        rebuild();
    }

    /** Stops watching incidents, and empties the queue. */
    public void stop() {
        incidentService.removeObserver(this);
        synchronized (queue) {
            queue.clear();
        }
    }

    /**
     * Throws the queue away and rebuilds it from every incident in the database that is open
     * and has no unit assigned. Subscribers are sent the new queue.
     */
    public void rebuild() {
        synchronized (queue) {
            queue.clear();
            for (Incident incident : incidentService.getAll()) {
                addIfQualifies(incident);
            }
        }
        publish();
    }

    /**
     * A new incident was saved: queue it if it qualifies.
     * @param incident the saved incident
     */
    @Override
    public void onIncidentAdded(Incident incident) {
        boolean changed;
        synchronized (queue) {
            changed = addIfQualifies(incident);
        }
        publishIfAffected(changed);
    }

    /**
     * An incident was edited. The old version is removed first, then the new version is queued
     * only if it still qualifies. This one rule covers every case:
     * resolved (leaves), re-opened (comes back), given a unit (leaves),
     * unit removed (comes back) and priority changed (moves).
     * @param incident the incident as it is now stored
     */
    @Override
    public void onIncidentUpdated(Incident incident) {
        boolean changed;
        synchronized (queue) {
            boolean removed = removeById(incident.getId());
            boolean added = addIfQualifies(incident);
            changed = removed || added;
        }
        publishIfAffected(changed);
    }

    /**
     * An incident was deleted: take it out of the queue if it was there.
     * @param incidentId the id of the deleted incident
     */
    @Override
    public void onIncidentDeleted(int incidentId) {
        boolean changed;
        synchronized (queue) {
            changed = removeById(incidentId);
        }
        publishIfAffected(changed);
    }

    // ===============================================
    // HELPERS
    // ===============================================
    /**
     * Turns a priority into a number where bigger means more urgent.
     * @param priority the priority, may be null
     * @return a rank; a missing priority ranks below everything
     */
    private static int rank(IncidentPriority priority) {
        return priority == null ? 0 : priority.getLevel();
    }

    /**
     * Publishes after an incident event. The queue may not have changed, but any incident can take
     * or release a unit, which moves every estimate; so with anything waiting, always publish.
     * @param queueChanged whether the event added or removed a queued incident
     */
    private void publishIfAffected(boolean queueChanged) {
        boolean anyWaiting;
        synchronized (queue) {
            anyWaiting = !queue.isEmpty();
        }
        if (queueChanged || anyWaiting) publish();
    }

    /**
     * Sends a fresh copy of the queue to every subscriber.
     */
    private void publish() {
        if (listeners.isEmpty()) return;

        LinkedList<QueueEntry> snapshot = getQueue();
        for (QueueListener listener : listeners) {
            // Each listener gets its own list, so one cannot change what another sees.
            listener.onQueueChanged(new LinkedList<>(snapshot));
        }
    }
    /**
     * The one rule for being in the queue: the incident is open (not resolved) and has no
     * unit assigned.
     * @param incident the incident to check, may be null
     * @return true if it belongs in the queue
     */
    private boolean qualifies(Incident incident) {
        return incident != null
                && incident.getStatus() != null
                && incident.getStatus() != IncidentStatus.RESOLVED
                && incident.getAssignedUnits().isEmpty();
    }

    /**
     * Adds a copy of the incident in its sorted place, if it qualifies.
     * @param incident the incident to add
     * @return true if it was added
     */
    private boolean addIfQualifies(Incident incident) {
        if (!qualifies(incident)) return false;

        // Store our own copy so nobody outside can change the queue's data.
        Incident copy = new Incident(incident);

        // Walk down the list and stop before the first incident that should come after this one.
        ListIterator<Incident> it = queue.listIterator();
        while (it.hasNext()) {
            if (ORDER.compare(copy, it.next()) < 0) {
                it.previous();   // step back so add() inserts before that incident
                break;
            }
        }
        it.add(copy);            // if the loop ran out, this adds at the end
        return true;
    }

    /**
     * returns the first incident of with a matching incident type from the queue.
     * @param type the type of the incident being searched for.
     * @return an incident or null if no incident of that type is found.
     */
    public Incident nextFor(IncidentType type){
        return nextFor(type, Incident.NEW_ID);
    }

    /**
     * returns the first incident with a matching incident type from the queue, skipping one incident.
     * @param type the type of the incident being searched for.
     * @param excludeId id of an incident to skip, e.g. the one that just released the unit
     * @return an incident or null if no other incident of that type is found.
     */
    public Incident nextFor(IncidentType type, int excludeId){
        synchronized (queue){
            return queue.stream()
                    .filter(e-> e.getType() == type && e.getId() != excludeId)
                    .findFirst()
                    .map(Incident::new)
                    .orElse(null);
        }
    }

    /**
     * Removes the incident with this id from the queue.
     * @param id the id to remove
     * @return true if something was removed
     */
    private boolean removeById(int id) {
        return queue.removeIf(queued -> queued.getId() == id);
    }
}