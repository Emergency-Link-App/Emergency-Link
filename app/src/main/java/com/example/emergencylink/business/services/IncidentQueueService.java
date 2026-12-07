package com.example.emergencylink.business.services;

import com.example.emergencylink.business.util.IncidentObserver;
import com.example.emergencylink.business.util.QueueListener;
import com.example.emergencylink.business.util.ResponseTimeEstimator;
import com.example.emergencylink.business.util.UnitAvailability;
import com.example.emergencylink.business.util.UserObserver;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.QueueEntry;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Keeps an in-memory queue of open incidents that have no unit yet, most urgent first,
 * and tells subscribers whenever it changes. Each queued incident comes with an estimated wait
 * for a unit to become free.
 */
public class IncidentQueueService implements IncidentObserver, UserObserver {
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
    private final UserService userService;
    private final LinkedList<Incident> queue = new LinkedList<>();
    private final List<QueueListener> listeners = new CopyOnWriteArrayList<>();
    private final ResponseTimeEstimator estimator;
    private final UnitService unitService;
    public IncidentQueueService(IncidentService incidentService, UserService userService,
                                UnitService unitService, ResponseTimeEstimator estimator) {
        this.incidentService = incidentService;
        this.userService = userService;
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
        int total = 0;       // units that have first responders
        int available = 0;   // of those, units that can be sent right now
        for (Unit unit : unitService.getAll()) {
            if (UnitAvailability.hasResponders(unit)) {
                total++;
                if (UnitAvailability.isAvailable(unit, userService)) available++;
            }
        }
        Duration average = estimator.averageHandlingTime(incidentService.getAll());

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
     * Starts the service: subscribes to incident and user changes, then builds the queue
     * from the database.
     */
    public void start() {
        // Subscribe first, so a change that happens while we build is not missed.
        incidentService.addObserver(this);
        userService.addObserver(this);
        rebuild();
    }

    /** Stops watching incidents and users, and empties the queue. */
    public void stop() {
        incidentService.removeObserver(this);
        userService.removeObserver(this);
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
        // Only bother subscribers if the queue really changed.
        if (changed) publish();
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
        if (changed) publish();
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
        if (changed) publish();
    }

    /**
     * A user was saved. A first responder's availability moves everyone's estimate, so
     * subscribers are sent a refreshed queue. Other kinds of user are ignored.
     * @param user the user that was saved
     */
    @Override
    public void onUserUpdated(User user) {
        if (user.getUserType() != UserType.FirstResponder) return;

        // With nothing waiting there is nothing to re-estimate.
        boolean anyWaiting;
        synchronized (queue) {
            anyWaiting = !queue.isEmpty();
        }
        if (anyWaiting) publish();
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
        synchronized (queue){
            return queue.stream()
                    .filter(e-> e.getType() == type)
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