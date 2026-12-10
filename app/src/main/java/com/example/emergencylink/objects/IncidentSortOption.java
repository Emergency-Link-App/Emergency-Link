package com.example.emergencylink.objects;

public enum IncidentSortOption implements  DisplayableEnum{

    STATUS_NEW_FIRST("Status (New first)"),
    PRIORITY_HIGH_FIRST("Priority (Highest first)"),
    PRIORITY_LOW_FIRST("Priority (Lowest first)"),
    NEWEST_FIRST("Newest first"),
    OLDEST_FIRST("Oldest first"),
    STATUS_IN_PROGRESS_FIRST("Status (In Progress first)"),
    STATUS_RESOLVED_FIRST("Status (Resolved first)"),
    TITLE("Title (A-Z)");

    private final String displayValue;

    IncidentSortOption(String displayValue) { this.displayValue = displayValue; }

    public String getDisplayValue() { return displayValue; }
}
