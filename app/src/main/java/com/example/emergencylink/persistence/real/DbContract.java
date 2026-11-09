package com.example.emergencylink.persistence.real;

public final class DbContract {
    public static final String DATABASE_NAME = "EmergencyLink.db";
    public static final int DATABASE_VERSION = 1;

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
                TITLE + " TEXT, " +
                DESCRIPTION + " TEXT, "+
                LOCATION + " TEXT," +
                TYPE + " TEXT,"+
                PRIORITY + " TEXT,"+
                STATUS + " TEXT"+
                ")";
        public static final String DROP_TABLE = "DROP TABLE IF EXISTS "+TABLE;
    }

    public static class IncidentResponders{
        public static final String TABLE = "IncidentUsers";
        public static final String RESPONDERID = "responderId";
        public static final String INCIDENTID = "incidentId";

        public static final String CREATE_TABLE = "CREATE TABLE " + TABLE+
                "("+
                RESPONDERID + " INTEGER,"+
                INCIDENTID + " INTEGER, "+
                "PRIMARY KEY("+
                RESPONDERID+
                ", "+
                INCIDENTID+
                "))";

        public static final String DROP_TABLE = "DROP TABLE IF EXISTS "+TABLE;
    }
}
