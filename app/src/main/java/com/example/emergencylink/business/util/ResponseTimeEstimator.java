package com.example.emergencylink.business.util;

import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentStatus;

import java.time.Duration;
import java.util.List;

/**
 * Estimates how long an incident will wait for a first responder.
 */
public class ResponseTimeEstimator {

    /** Used until there are resolved incidents to learn from. */
    private static final Duration DEFAULT_HANDLING_TIME = Duration.ofMinutes(30);

    /**
     * Estimates how long the incident at this position waits for a responder.
     * <p>
     * Free responders take the first incidents right away. After that, incidents are handled
     * in "waves": every responder takes one, finishes it in about the average handling time,
     * then takes the next. So the estimate is (wave number) x (average handling time).
     *
     * @param index 0-based position in the queue
     * @param available how many first responders are Available now
     * @param total how many first responders exist
     * @param average the average time one incident takes to handle
     * @return zero if a responder is free for it, or null if there are no responders at all
     */
    public Duration estimateWait(int index, int available, int total, Duration average) {
        // No responders exist, so any estimate would be made up.
        if (total == 0) return null;

        // A free responder is waiting for exactly this incident.
        if (index < available) return Duration.ZERO;

        // Otherwise it waits for wave 1, 2, 3... of responders to finish their incidents.
        int wave = 1 + (index - available) / total;
        return average.multipliedBy(wave);
    }

    /**
     * Works out how long a resolved incident typically took (created until last updated).
     * @param incidents the incidents to learn from; unresolved ones are ignored
     * @return the average, or the default when no resolved incident has usable times yet
     */
    public Duration averageHandlingTime(List<Incident> incidents) {
        long totalMillis = 0;
        int count = 0;
        for (Incident incident : incidents) {
            if (incident.getStatus() == IncidentStatus.RESOLVED
                    && incident.getCreated() != null && incident.getUpdated() != null) {
                long millis = Duration.between(incident.getCreated(), incident.getUpdated()).toMillis();
                // Ignore zero or negative times, which would only skew the average.
                if (millis > 0) {
                    totalMillis += millis;
                    count++;
                }
            }
        }
        return count == 0 ? DEFAULT_HANDLING_TIME : Duration.ofMillis(totalMillis / count);
    }
}
