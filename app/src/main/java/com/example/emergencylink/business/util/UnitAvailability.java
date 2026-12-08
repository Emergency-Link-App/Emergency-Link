package com.example.emergencylink.business.util;

import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.Unit;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * Decides whether a unit can be sent to an incident. Incidents are the source of truth: a unit
 * is busy while an unresolved incident has it assigned, and its responders are busy because
 * their unit is.
 */
public final class UnitAvailability {
    private UnitAvailability() {}

    /**
     * A unit can only be assigned if it has first responders.
     * @param unit the unit to check
     * @return true if at least one first responder is assigned to the unit
     */
    public static boolean hasResponders(Unit unit) {
        return !unit.getAssignedResponders().isEmpty();
    }

    /**
     * Collects the ids of every unit held by an unresolved incident.
     * @param incidents the incidents to look through; null entries are skipped
     * @return a new set of busy unit ids
     */
    public static Set<Integer> busyUnitIds(Collection<Incident> incidents) {
        Set<Integer> busy = new HashSet<>();
        if (incidents == null) return busy;
        for (Incident incident : incidents) {
            if (incident == null || incident.getStatus() == IncidentStatus.RESOLVED) continue;
            busy.addAll(incident.getAssignedUnits());
        }
        return busy;
    }

    /**
     * A unit is available when it has first responders and is not held by any unresolved incident.
     * @param unit the unit to check
     * @param busyUnitIds ids of units held by unresolved incidents, from {@link #busyUnitIds}
     * @return true if the unit can be assigned to an incident right now
     */
    public static boolean isAvailable(Unit unit, Set<Integer> busyUnitIds) {
        return hasResponders(unit) && !busyUnitIds.contains(unit.getId());
    }

    /**
     * A unit is available when it has first responders and is not held by any unresolved incident.
     * @param unit the unit to check
     * @param incidents every stored incident
     * @return true if the unit can be assigned to an incident right now
     */
    public static boolean isAvailable(Unit unit, Collection<Incident> incidents) {
        return isAvailable(unit, busyUnitIds(incidents));
    }
}
