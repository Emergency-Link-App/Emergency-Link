package com.example.emergencylink.persistence.real;

/**
 * Defines the database schema for EmergencyLink.
 * Contains table names, column names, and SQL statements used to create
 * and drop tables. Centralizing these values helps maintain consistency
 * across database operations.
 */
public final class DbContract {
    public static final String DATABASE_NAME = "EmergencyLink.db";

    // this is purposefully null. null name creates an in-memory db.
    public static final String TEST_DB_NAME = null;

    // this needs to be incremented when we make changes to a table or add a table.
    public static final int DATABASE_VERSION = 10;

    /**
     * Defines the incidents table, which stores information about emergency incidents.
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

        /** SQL statement used to create the incidents table. */
        public static final String CREATE_TABLE = "CREATE TABLE " + TABLE +
                "(" +
                ID + " INTEGER PRIMARY KEY," +
                TITLE + " TEXT NOT NULL, " +
                DESCRIPTION + " TEXT NOT NULL, " +
                LOCATION + " TEXT NOT NULL," +
                TYPE + " TEXT NOT NULL," +
                PRIORITY + " TEXT NOT NULL," +
                STATUS + " TEXT NOT NULL, " +
                UPDATED + " TEXT, " +
                CREATED + " TEXT )";

        /** SQL statement used to drop the incidents table. */
        public static final String DROP_TABLE = "DROP TABLE IF EXISTS "+TABLE;
    }

    /** Defines which units are assigned to which incidents (an incident can have several units). */
    public static final class IncidentUnits{
        public static final String TABLE = "incidentUnits";
        public static final String INCIDENT_ID = "incidentId";
        public static final String UNIT_ID = "unitId";

        /** SQL statement used to create the incident units table. */
        public static final String CREATE_TABLE = "CREATE TABLE " + TABLE +
                "(" + INCIDENT_ID + " INTEGER NOT NULL, " +
                UNIT_ID + " INTEGER NOT NULL, " +
                "PRIMARY KEY(" + INCIDENT_ID + ", " + UNIT_ID + "), " +
                "FOREIGN KEY (" + INCIDENT_ID + ") REFERENCES " + Incidents.TABLE + "(" + Incidents.ID + ") ON DELETE CASCADE, " +
                "FOREIGN KEY (" + UNIT_ID + ") REFERENCES " + Unit.TABLE + "(" + Unit.ID + "))";

        /** SQL statement used to drop the incident units table. */
        public static final String DROP_TABLE = "DROP TABLE IF EXISTS " + TABLE;
    }

    /**
     * Legacy table, no longer created. Existed up to database version 8 and was dropped in
     * version 9. Its job (which responders were on an incident) is now done by assigning units:
     * see {@link IncidentUnits}. Only kept so upgrades from version 8 or earlier can drop it.
     */
    public static final class IncidentResponders{
        public static final String TABLE = "incidentResponders";
        public static final String DROP_TABLE = "DROP TABLE IF EXISTS "+TABLE;
    }

    /**
     * Defines the users table, which stores basic user account information.
     */
    public static final class Users{
        public static final String TABLE = "users";
        public static final String ID = "id";
        public static final String FIRSTNAME = "firstName";
        public static final String LASTNAME = "lastName";
        public static final String USERTYPE = "userType";
        public static final String USERNAME = "userName";

        /** SQL statement used to create the users table. */
        public static String CREATE_TABLE = "CREATE TABLE " + TABLE+
                "(" +
                ID + " INTEGER PRIMARY KEY," +
                FIRSTNAME + " TEXT NOT NULL, " +
                LASTNAME + " TEXT NOT NULL, "+
                USERTYPE + " TEXT NOT NULL," +
                USERNAME + " TEXT NOT NULL UNIQUE"+
                ")";

        /** SQL statement used to drop the users table. */
        public static final String DROP_TABLE = "DROP TABLE IF EXISTS "+TABLE;

        /**
         * Base query joining users with their responder details.
         * Allows user records and responder-specific information to be retrieved together.
         */
        public static final String BASE_QUERY = "SELECT * FROM " + TABLE
                + " LEFT JOIN " + DbContract.ResponderDetails.TABLE
                + " ON " + TABLE+ "." +DbContract.Users.ID
                + " = " + DbContract.ResponderDetails.TABLE+"."+DbContract.ResponderDetails.USERID;
    }

    /**
     * Defines additional information stored for first responder accounts.
     */
    public static final class ResponderDetails{
        public static final String TABLE = "responderDetails";
        public static final String USERID = "userId";
        public static final String CALL_STATUS = "callStatus";
        public static final String INCIDENT_TYPE = "incidentType";

        /** SQL statement used to create the responder details table. */
        public static String CREATE_TABLE = "CREATE TABLE " + TABLE+
                "(" +
                USERID + " INTEGER PRIMARY KEY, " +
                CALL_STATUS + " TEXT NOT NULL, " +
                INCIDENT_TYPE + " TEXT NOT NULL, "+
                "FOREIGN KEY (" + USERID +
                ") REFERENCES " + Users.TABLE +
                " ("+ Users.ID +") ON DELETE CASCADE)";

        /** SQL statement used to drop the responder details table. */
        public static final String DROP_TABLE = "DROP TABLE IF EXISTS "+TABLE;
    }

    /**
     * Defines the credentials table, which stores usernames, passwords, and salts.
     */
    public static final class Credentials{
        public static final String  TABLE = "credentials";
        public static final String USER_NAME= "username";
        public static final String PASSWORD = "password";
        public static final String SALT = "salt";

        /** SQL statement used to create the credentials table. */
        public static String CREATE_TABLE ="CREATE TABLE " + TABLE+
                "("+
                USER_NAME +" TEXT PRIMARY KEY, "+
                PASSWORD +" TEXT NOT NULL, "+
                SALT+" TEXT NOT NULL, "+
                "FOREIGN KEY (" + USER_NAME +
                ") REFERENCES " + Users.TABLE +
                " ("+ Users.USERNAME +") ON DELETE CASCADE ON UPDATE CASCADE)";

        /** SQL statement used to drop the credentials table. */
        public static final String DROP_TABLE = "DROP TABLE IF EXISTS "+ TABLE;

    }

    /**
     * Defines the unit table, which stores information about registered units.
     */
    public static final class Unit{
        public static String TABLE = "unit";
        public static String ID = "id";
        public static String UNIT_NAME = "unitName";
        public static String UNIT_TYPE = "unitType";
        public static String ASSIGNED_LOCATION = "assignedLocation";
        public static String CALL_STATUS = "callStatus";
        public static String DELETED = "deleted";

        /** SQL statement used to create the unit table. */
        public static String CREATE_TABLE = "CREATE TABLE " + TABLE+
                "("+ID + " INTEGER PRIMARY KEY, "+
                UNIT_NAME + " TEXT NOT NULL, "+
                UNIT_TYPE + " TEXT NOT NULL, "+
                ASSIGNED_LOCATION + " TEXT NOT NULL, " +
                CALL_STATUS + " TEXT NOT NULL, " +
                DELETED + " INTEGER NOT NULL DEFAULT 0)";

        /** SQL statement used to drop the unit table. */
        public static final String DROP_TABLE = "DROP TABLE IF EXISTS "+TABLE;
    }

    /**
     * Defines the relationship between units and their assigned responders.
     */
    public static final class UnitResponders{
        public static String TABLE = "unitResponders";
        public static final String RESPONDER_ID ="responderId";
        public static final String UNIT_ID = "unitId";

        /** SQL statement used to create the unit responders table. */
        public static final String CREATE_TABLE = "CREATE TABLE "+ TABLE+
                "("+RESPONDER_ID+" INTEGER, "+
                UNIT_ID + " INTEGER NOT NULL, "+
                "PRIMARY KEY("+ UNIT_ID+", "+RESPONDER_ID+"), "+
                "FOREIGN KEY("+ UNIT_ID +") REFERENCES "+ Unit.TABLE +"("+Unit.ID+") ON DELETE CASCADE)";

        /** SQL statement used to drop the unit responders table. */
        public static final String DROP_TABLE = "DROP TABLE IF EXISTS "+ TABLE;
    }

    /**
     * Defines the history table, which stores records of actions and events.
     */
    public static final class History{
        public static final String TABLE = "history";
        public static final String TYPE = "type";
        public static final String OBJECT_ID = "objectID";
        public static final String USER_ID = "userId";
        public static final String DATE_TIME = "dateTime";
        public static final String DESCRIPTION = "description";

        /** SQL statement used to create the history table. */
        public static String CREATE_TABLE = "CREATE TABLE " + TABLE+
                "(ID INTEGER PRIMARY KEY,"+
                TYPE + " TEXT NOT NULL, " +
                OBJECT_ID + " INTEGER NOT NULL, "+
                USER_ID+ " INTEGER NOT NULL, " +
                DATE_TIME + " TEXT NOT NULL, " +
                DESCRIPTION + " TEXT NOT NULL)";

        /** SQL statement used to drop the history table. */
        public static String DROP_TABLE = "DROP TABLE IF EXISTS " + TABLE;

    }

    public static final class Addresses{
        public static final String TABLE = "addresses";
        public static final String ADDRESS = "address";
        public static final String LATITUDE = "latitude";
        public static final String LONGITUDE = "longitude";

        public static final String CREATE_TABLE = "CREATE TABLE "+ TABLE+
                "(" + ADDRESS + " TEXT PRIMARY KEY, "+
                LATITUDE + " DECIMAL NOT NULL, "+
                LONGITUDE + " DECIMAL NOT NULL)";
        public static String DROP_TABLE = "DROP TABLE IF EXISTS " + TABLE;
    }

}