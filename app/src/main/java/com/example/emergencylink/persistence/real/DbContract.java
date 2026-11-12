package com.example.emergencylink.persistence.real;

/**
 * This class creates contract for our databases. It determines what columns are called, what the tables
 * will be called, how tables are created and what happens when we drop the table. Use this to keep
 * consistent table and row names and avoid typos.
 */
public final class DbContract {
    public static final String DATABASE_NAME = "EmergencyLink.db";

    //this needs to be incremented when we make changes to a table or add a table.
    public static final int DATABASE_VERSION = 1;

    /**
     * Incidents table stores all incident created.
     */
    public static final class Incidents{

        public static final String TABLE = "incidents";
        public static final String ID = "id";
        public static final String TITLE = "title";
        public static final String DESCRIPTION = "description";
        public static final String LOCATION = "location";
        public static final String TYPE = "type";
        public static final String PRIORITY = "priority";
        public static final String STATUS = "status";

        public static final String CREATE_TABLE = "CREATE TABLE " + TABLE+
                "(" +
                ID + " INTEGER PRIMARY KEY," +
                TITLE + " TEXT NOT NULL, " +
                DESCRIPTION + " TEXT NOT NULL, "+
                LOCATION + " TEXT NOT NULL," +
                TYPE + " TEXT NOT NULL,"+
                PRIORITY + " TEXT NOT NULL,"+
                STATUS + " TEXT NOT NULL"+
                ")";
        public static final String DROP_TABLE = "DROP TABLE IF EXISTS "+TABLE;
    }

    /**
     * Incident Responders is the table to store the responders associated with an incident.
     */
    public static class IncidentResponders{
        public static final String TABLE = "incidentResponders";
        public static final String RESPONDERID = "responderId";
        public static final String INCIDENTID = "incidentId";

        public static final String CREATE_TABLE = "CREATE TABLE " + TABLE+
                "("+
                RESPONDERID + " INTEGER NOT NULL,"+
                INCIDENTID + " INTEGER NOT NULL, "+
                "PRIMARY KEY("+
                RESPONDERID+
                ", "+
                INCIDENTID+
                ")," +
                "FOREIGN KEY (" + IncidentResponders.INCIDENTID +
                ") REFERENCES " + Incidents.TABLE +
                "(" + Incidents.ID +") "+
                "ON DELETE CASCADE " +
                ")";

        public static final String DROP_TABLE = "DROP TABLE IF EXISTS "+TABLE;
    }
}
