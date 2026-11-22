package com.example.emergencylink.objects;

/**
 * The kinds of action that can be recorded in an incident's history.
 */
public enum ActionType {
    /** An existing incident was edited. */
    EDIT,
    /** A new incident was created. */
    CREATE,
    /** An incident was deleted. */
    DELETE,
}