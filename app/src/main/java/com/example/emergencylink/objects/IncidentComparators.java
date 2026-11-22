package com.example.emergencylink.objects;

import java.util.Comparator;

/**
 * Utility class that builds the comparators used to sort incidents. It cannot be instantiated.
 */
public final class IncidentComparators {
    private IncidentComparators() {}

    /**
     * Returns the comparator for a sort option. Ids stand in for age, since higher ids are newer.
     * Priority sorts break ties by newest first, and the status sorts put the chosen status first
     * and then order by priority and newest.
     *
     * @param sort the sort option; null is treated as PRIORITY_HIGH_FIRST
     * @return a comparator that orders incidents the way the option describes
     */
    //This is a comparator, it needs to use switch case. Used for sorting.
    public static Comparator<Incident> forSort(IncidentSortOption sort) {
        if (sort == null) sort = IncidentSortOption.PRIORITY_HIGH_FIRST;
        switch (sort) {
            case PRIORITY_LOW_FIRST:
                return (a, b) -> a.getPriority().compareTo(b.getPriority());
            case NEWEST_FIRST:
                return (a, b) -> Integer.compare(b.getId(), a.getId());
            case OLDEST_FIRST:
                return (a, b) -> Integer.compare(a.getId(), b.getId());
            case STATUS_NEW_FIRST:
                return statusFirst(IncidentStatus.NEW);
            case STATUS_IN_PROGRESS_FIRST:
                return statusFirst(IncidentStatus.IN_PROGRESS);
            case STATUS_RESOLVED_FIRST:
                return statusFirst(IncidentStatus.RESOLVED);
            case TITLE:
                return (a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle());
            case PRIORITY_HIGH_FIRST:
            default:
                return (a, b) -> {
                    int cmp = b.getPriority().compareTo(a.getPriority());
                    return cmp != 0 ? cmp : Integer.compare(b.getId(), a.getId());
                };
        }
    }

    /**
     * Builds a comparator that places incidents with the given status first. The remaining
     * statuses follow in enum order, and incidents with the same status are ordered by highest
     * priority and then newest.
     *
     * @param first the status that should come first
     * @return the status-first comparator
     */
    private static Comparator<Incident> statusFirst(IncidentStatus first) {
        return (a, b) -> {
            int rankA = a.getStatus() == first ? -1 : a.getStatus().ordinal();
            int rankB = b.getStatus() == first ? -1 : b.getStatus().ordinal();
            int cmp = Integer.compare(rankA, rankB);
            if (cmp != 0) return cmp;
            cmp = b.getPriority().compareTo(a.getPriority());
            return cmp != 0 ? cmp : Integer.compare(b.getId(), a.getId());
        };
    }
}