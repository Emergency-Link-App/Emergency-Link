package com.example.emergencylink.objects;

import java.time.Duration;

/**
 * One row of the incident queue: a waiting incident, its place in line, and an estimate of
 * how long it will wait for a first responder.
 */
public class QueueEntry {
    private final Incident incident;
    private final int position;
    private final Duration estimatedWait;

    /**
     * Creates an entry.
     * @param incident the waiting incident; a copy;
     * @param position the 1-based place in the queue (1 = next in line)
     * @param estimatedWait the estimated wait for a responder, {@link Duration#ZERO} if one
     *                      is free now, or null if it cannot be estimated
     */
    public QueueEntry(Incident incident, int position, Duration estimatedWait) {
        this.incident = new Incident(incident);
        this.position = position;
        this.estimatedWait = estimatedWait;
    }

    /**
     * Returns the waiting incident.
     * @return a copy of the incident, so changing it does not affect the queue
     */
    public Incident getIncident() {
        return new Incident(incident);
    }

    /**
     * Returns the place in the queue.
     * @return the 1-based position (1 = next in line)
     */
    public int getPosition() {
        return position;
    }

    /**
     * Returns the estimated time until a responder can take this incident.
     * @return the estimate, {@link Duration#ZERO} if a responder is free now, or null if it
     *         cannot be estimated (for example, there are no first responders at all).
     */
    public Duration getEstimatedWait() {
        return estimatedWait;
    }
}
