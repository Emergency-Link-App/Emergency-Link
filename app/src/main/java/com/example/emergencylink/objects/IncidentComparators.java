package com.example.emergencylink.objects;

import java.util.Comparator;

public final class IncidentComparators {
    private IncidentComparators() {}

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