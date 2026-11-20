package com.example.emergencylink.persistence.real;

/**
 * This class creates contract for our databases. It determines what columns are called, what the tables
 * will be called, how tables are created and what happens when we drop the table. Use this to keep
 * consistent table and row names and avoid typos.
 */
public final class DbContract {
    public static final String DATABASE_NAME = "EmergencyLink.db";

    //this is purposefully null. null name creates an in-memory db.
    public static final String TEST_DB_NAME = null;

    //this needs to be incremented when we make changes to a table or add a table.
    public static final int DATABASE_VERSION = 6;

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
        public static final String UPDATED = "updated";
        public static final String CREATED = "created";

        public static final String CREATE_TABLE = "CREATE TABLE " + TABLE+
                "(" +
                ID + " INTEGER PRIMARY KEY," +
                TITLE + " TEXT NOT NULL, " +
                DESCRIPTION + " TEXT NOT NULL, "+
                LOCATION + " TEXT NOT NULL," +
                TYPE + " TEXT NOT NULL,"+
                PRIORITY + " TEXT NOT NULL,"+
                STATUS + " TEXT NOT NULL, "+
                UPDATED + " TEXT, " +
                CREATED + " TEXT)";
        public static final String DROP_TABLE = "DROP TABLE IF EXISTS "+TABLE;
    }

    /**
     * Incident Responders is the table to store the responders associated with an incident.
     */
    public static final class IncidentResponders{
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

    /**
     * Users table
     */
    public static final class Users{
        public static final String TABLE = "users";
        public static final String ID = "id";
        public static final String FIRSTNAME = "firstName";
        public static final String LASTNAME = "lastName";
        public static final String USERTYPE = "userType";
        public static final String USERNAME = "userName";

        public static String CREATE_TABLE = "CREATE TABLE " + TABLE+
                "(" +
                ID + " INTEGER PRIMARY KEY," +
                FIRSTNAME + " TEXT NOT NULL, " +
                LASTNAME + " TEXT NOT NULL, "+
                USERTYPE + " TEXT NOT NULL," +
                USERNAME + " TEXT NOT NULL UNIQUE"+
                ")";
        public static final String DROP_TABLE = "DROP TABLE IF EXISTS "+TABLE;

        public static final String BASE_QUERY = "SELECT * FROM " + TABLE
                + " LEFT JOIN " + DbContract.ResponderDetails.TABLE
                + " ON " + TABLE+ "." +DbContract.Users.ID
                + " = " + DbContract.ResponderDetails.TABLE+"."+DbContract.ResponderDetails.USERID;
    }

    public static final class ResponderDetails{
        public static final String TABLE = "responderDetails";
        public static final String USERID = "userId";
        public static final String CALL_STATUS = "callStatus";
        public static final String INCIDENT_TYPE = "incidentType";

        public static String CREATE_TABLE = "CREATE TABLE " + TABLE+
                "(" +
                USERID + " INTEGER PRIMARY KEY, " +
                CALL_STATUS + " TEXT NOT NULL, " +
                INCIDENT_TYPE + " TEXT NOT NULL, "+
                "FOREIGN KEY (" + USERID +
                ") REFERENCES " + Users.TABLE +
                " ("+ Users.ID +") ON DELETE CASCADE)";

        public static final String DROP_TABLE = "DROP TABLE IF EXISTS "+TABLE;
    }

    public static final class Credentials{
        public static final String  TABLE = "credentials";
        public static final String USER_NAME= "username";
        public static final String PASSWORD = "password";
        public static final String SALT = "salt";

        public static String CREATE_TABLE ="CREATE TABLE " + TABLE+
                "("+
                USER_NAME +" TEXT PRIMARY KEY, "+
                PASSWORD +" TEXT NOT NULL, "+
                SALT+" TEXT NOT NULL, "+
                "FOREIGN KEY (" + USER_NAME +
                ") REFERENCES " + Users.TABLE +
                " ("+ Users.USERNAME +") ON DELETE CASCADE ON UPDATE CASCADE)";
        public static final String DROP_TABLE = "DROP TABLE IF EXISTS "+ TABLE;

    }

    public static final class Unit{
        public static String TABLE = "unit";
        public static String ID = "id";
        public static String UNIT_NAME = "unitName";
        public static String UNIT_TYPE = "unitType";
        public static String ASSIGNED_LOCATION = "assignedLocation";

        public static String CREATE_TABLE = "CREATE TABLE " + TABLE+
                "("+ID + " INTEGER PRIMARY KEY, "+
                UNIT_NAME + " TEXT NOT NULL, "+
                UNIT_TYPE + " TEXT NOT NULL, "+
                ASSIGNED_LOCATION + " TEXT NOT NULL)";

        public static final String DROP_TABLE = "DROP TABLE IF EXISTS "+TABLE;
    }

    public static final class UnitResponders{
        public static String TABLE = "unitResponders";
        public static final String RESPONDER_ID ="responderId";
        public static final String UNIT_ID = "unitId";

        public static final String CREATE_TABLE = "CREATE TABLE "+ TABLE+
                "("+RESPONDER_ID+" INTEGER, "+
                UNIT_ID + " INTEGER NOT NULL, "+
                "PRIMARY KEY("+ UNIT_ID+", "+RESPONDER_ID+"), "+
                "FOREIGN KEY("+ UNIT_ID +") REFERENCES "+ Unit.TABLE +"("+Unit.ID+") ON DELETE CASCADE)";

        public static final String DROP_TABLE = "DROP TABLE IF EXISTS "+ TABLE;
    }

    public static final class History{
        public static final String TABLE = "history";
        public static final String TYPE = "type";
        public static final String OBJECT_ID = "objectID";
        public static final String USER_ID = "userId";
        public static final String DATE_TIME = "dateTime";
        public static final String DESCRIPTION = "description";

        public static String CREATE_TABLE = "CREATE TABLE " + TABLE+
                "(ID INTEGER PRIMARY KEY,"+
                TYPE + " TEXT NOT NULL, " +
                OBJECT_ID + " INTEGER NOT NULL, "+
                USER_ID+ " INTEGER NOT NULL, " +
                DATE_TIME + " TEXT NOT NULL, " +
                DESCRIPTION + " TEXT NOT NULL)";

        public static String DROP_TABLE = "DROP TABLE IF EXISTS " + TABLE;

    }

}
