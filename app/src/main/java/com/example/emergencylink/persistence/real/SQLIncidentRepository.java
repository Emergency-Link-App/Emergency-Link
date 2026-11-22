package com.example.emergencylink.persistence.real;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentComparators;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.persistence.interfaces.IncidentRepository;
import com.example.emergencylink.persistence.query.IncidentQuery;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Implements incident storage, retrieval, searching, and updating using an SQL database.
 */
public class SQLIncidentRepository implements IncidentRepository {

    private AppDatabaseHelper dbHelper;

    //Constructor requires a DBHelper
    public SQLIncidentRepository(AppDatabaseHelper helper){
        this.dbHelper = helper;
    }

    /**
     * Deletes an incident with the specified ID.
     *
     * @param id the ID of the incident to delete
     * @return true if an incident was deleted, false otherwise
     */
    @Override
    public boolean delete(int id) {
        String whereClause =  DbContract.Incidents.ID + " = ?";
        SupportSQLiteDatabase db = dbHelper.getWritableDatabase();
        int rowsDeleted = 0;
        db.beginTransaction();
        try{
            rowsDeleted = db.delete(DbContract.Incidents.TABLE,whereClause, new String[]{Integer.toString(id)});

            db.setTransactionSuccessful();
        }finally{
            db.endTransaction();
        }
        return rowsDeleted >0;
    }

    /**
     * Adds an incident to the database and assigns it the generated database ID.
     *
     * @param incident the incident to add
     * @return the incident with its assigned database ID
     * @throws IllegalArgumentException if the incident is null
     */
    @Override
    public Incident add(Incident incident) {
        if(incident == null){
            throw new IllegalArgumentException("Incident must not be null");
        }
        SupportSQLiteDatabase db = dbHelper.getWritableDatabase();
        int incidentId = -1;
        db.beginTransaction();
        try{
            ContentValues values = getIncidentContentValues(incident);

            //Add the incident to the DB
            incidentId = (int)db.insert(DbContract.Incidents.TABLE, SQLiteDatabase.CONFLICT_ABORT, values);


            //Add the responders
            for(int responderId : incident.getAssignedResponders()){
                ContentValues join = new ContentValues();
                join.put(DbContract.IncidentResponders.INCIDENTID, incidentId);
                join.put(DbContract.IncidentResponders.RESPONDERID, responderId);
                db.insert(DbContract.IncidentResponders.TABLE, SQLiteDatabase.CONFLICT_ABORT, join);
            }
            db.setTransactionSuccessful();
        }finally{
            db.endTransaction();
        }
        incident.setId(incidentId);
        return incident;
    }

    /**
     * Retrieves an incident by its ID, including its assigned responders.
     *
     * @param id the ID of the incident to retrieve
     * @return the matching incident, or null if it is not found
     */
    @Override
    public Incident getById(int id) {
        Incident result = null;
        SupportSQLiteDatabase db = dbHelper.getReadableDatabase();

        //Get incident
        String incidentQuery = "SELECT * FROM " +
                DbContract.Incidents.TABLE +
                " WHERE " + DbContract.Incidents.ID+ " = ?";


        try(Cursor cursor = db.query(incidentQuery,new String[]{String.valueOf(id)})){
            if(cursor.moveToFirst()){
                result = getIncidentFromCursor(cursor);
            }
        }

        //If incident was not found skip getting responders.
        if(result !=null){
            //Get list of responders
            ArrayList<Integer> usersList = new ArrayList<>();
            String usersQuery = "SELECT " +DbContract.IncidentResponders.RESPONDERID +
                    " FROM " + DbContract.IncidentResponders.TABLE +
                    " WHERE " + DbContract.IncidentResponders.INCIDENTID + " = ?";
            try(Cursor cursor = db.query(usersQuery, new String[]{String.valueOf(id)})){
                if(cursor.moveToFirst()){
                    do{
                        usersList.add(cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.IncidentResponders.RESPONDERID)));
                    }while(cursor.moveToNext());
                }
            }
            result.replaceAssignedResponders(usersList);

        }


        return result;
    }

    /**
     * Retrieves all incidents from the database, including their assigned responders.
     *
     * @return an ArrayList containing all stored incidents
     */
    @Override
    public ArrayList<Incident> getAll() {
        HashMap<Integer, ArrayList<Integer>> respondersByIncident = new HashMap<>();
        ArrayList<Incident> incidents = new ArrayList<>();
        SupportSQLiteDatabase db = dbHelper.getReadableDatabase();
        String responderQuery = "SELECT " +DbContract.IncidentResponders.RESPONDERID +
                ", " + DbContract.IncidentResponders.INCIDENTID +
                " FROM " + DbContract.IncidentResponders.TABLE;

        //Get Incidents from DB
        String incidentQuery = "SELECT * FROM " + DbContract.Incidents.TABLE;
        try(Cursor cursor = db.query(incidentQuery)){
            if(cursor.moveToFirst()){
                do{
                    //Get the incident id and put it in the hashMap with an empty ArrayList.
                    int incidentId = cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.Incidents.ID));
                    respondersByIncident.put(incidentId,new ArrayList<>());
                    incidents.add(getIncidentFromCursor(cursor));
                }while(cursor.moveToNext());
            }
        }

        //Get responders from DB.
        try(Cursor cursor = db.query(responderQuery)){
            if(cursor.moveToFirst()){
                do{


                    int incidentId = cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.IncidentResponders.INCIDENTID));
                    int responderId = cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.IncidentResponders.RESPONDERID));
                    ArrayList<Integer> usersList = respondersByIncident.get(incidentId);
                    if(usersList !=null){
                        usersList.add(responderId);
                    }else{
                        throw new IllegalStateException("DB contains first responders (" + responderId+ ") for " +
                                "incident and ("+ incidentId+ ") that does not exist");
                    }

                }while(cursor.moveToNext());
            }
        }
        for (Incident incident: incidents) {
            incident.replaceAssignedResponders(respondersByIncident.get(incident.getId()));
        }

        return incidents;
    }

    /**
     * Finds incidents matching the supplied query criteria.
     * Results are sorted according to the query's sort option and limited if requested.
     *
     * @param query the criteria used to filter incidents
     * @return a list of matching incidents
     */
    @Override
    public List<Incident> find(IncidentQuery query) {
        List<String> where = new ArrayList<>();
        List<String> args = new ArrayList<>();

        if (query.getId() > Incident.NEW_ID) {
            where.add(DbContract.Incidents.ID + " = ?");
            args.add(String.valueOf(query.getId()));
        }
        if (query.getTitle() != null) {
            where.add(DbContract.Incidents.TITLE + " = ?");
            args.add(query.getTitle());
        }
        if (query.getDescription() != null) {
            where.add(DbContract.Incidents.DESCRIPTION + " = ?");
            args.add(query.getDescription());
        }
        if (query.getLocation() != null) {
            where.add(DbContract.Incidents.LOCATION + " = ?");
            args.add(query.getLocation());
        }
        if (query.getStatus() != null) {
            where.add(DbContract.Incidents.STATUS + " = ?");
            args.add(query.getStatus().name());
        }
        if (query.getType() != null) {
            where.add(DbContract.Incidents.TYPE + " = ?");
            args.add(query.getType().name());
        }
        if (query.getPriority() != null) {
            where.add(DbContract.Incidents.PRIORITY + " = ?");
            args.add(query.getPriority().name());
        }

        // Incident must have at least one of the listed responders.
        List<Integer> responders = query.getAssignedResponders();
        if (responders != null && !responders.isEmpty()) {
            StringBuilder marks = new StringBuilder();
            for (int i = 0; i < responders.size(); i++) {
                marks.append(i == 0 ? "?" : ",?");
                args.add(String.valueOf(responders.get(i)));
            }
            where.add(DbContract.Incidents.ID + " IN (SELECT " + DbContract.IncidentResponders.INCIDENTID
                    + " FROM " + DbContract.IncidentResponders.TABLE
                    + " WHERE " + DbContract.IncidentResponders.RESPONDERID + " IN (" + marks + "))");
        }

        String sql = "SELECT " + DbContract.Incidents.ID + " FROM " + DbContract.Incidents.TABLE;
        if (!where.isEmpty()) {
            sql += " WHERE " + String.join(" AND ", where);
        }

        List<Incident> loaded = loadByIds(sql, args.toArray(new String[0]));
        loaded.sort(IncidentComparators.forSort(query.getSort()));

        Integer limit = query.getLimit();
        if (limit != null && loaded.size() > limit) {
            loaded = new ArrayList<>(loaded.subList(0, limit));
        }
        return loaded;
    }


    /**
     * Retrieves incidents assigned to a specific first responder.
     *
     * @param id the ID of the first responder
     * @param limit the maximum number of incidents to return, or null for no limit
     * @return a list of incidents assigned to the specified responder
     */
    @Override
    public List<Incident> findByUserID(int id, Integer limit) {
        String sql = "SELECT " + DbContract.IncidentResponders.INCIDENTID
                + " FROM " + DbContract.IncidentResponders.TABLE
                + " WHERE " + DbContract.IncidentResponders.RESPONDERID + " = ?"
                + " ORDER BY " + DbContract.IncidentResponders.INCIDENTID;
        if (limit != null) {
            sql += " LIMIT " + limit;
        }
        return loadByIds(sql, new String[]{String.valueOf(id)});
    }

    /**
     * Executes a query that returns incident IDs, then loads each complete incident.
     *
     * @param sql the SQL query that selects incident IDs
     * @param args the arguments supplied to the SQL query
     * @return a list of incidents corresponding to the returned IDs
     */
    private List<Incident> loadByIds(String sql, String[] args) {
        SupportSQLiteDatabase db = dbHelper.getReadableDatabase();
        List<Integer> ids = new ArrayList<>();
        try (Cursor cursor = db.query(sql, args)) {
            while (cursor.moveToNext()) {
                ids.add(cursor.getInt(0));
            }
        }
        List<Incident> result = new ArrayList<>();
        for (int incidentId : ids) {
            Incident incident = getById(incidentId);
            if (incident != null) {
                result.add(incident);
            }
        }
        return result;
    }

    /**
     * Updates an existing incident and its assigned responders.
     *
     * @param incident the incident containing the updated information
     * @return the updated incident, or null if no incident with its ID exists
     * @throws IllegalArgumentException if the incident is null
     */
    @Override
    public Incident update(Incident incident) {
        if(incident ==null){
            throw new IllegalArgumentException("Incident must not be null");
        }
        SupportSQLiteDatabase db = dbHelper.getWritableDatabase();

        db.beginTransaction();
        try{

            //Update the Incidents table
            ContentValues values = getIncidentContentValues(incident);
            String whereClause = DbContract.Incidents.ID + " = ?";
            String[] idArg = {String.valueOf(incident.getId())};
            int rows = db.update(DbContract.Incidents.TABLE, SQLiteDatabase.CONFLICT_NONE,values,whereClause,idArg);

            //We return null if no rows were affected meaning there was no such incident.
            if(rows ==0){
                return null;
            }

            //Update the IncidentResponders table.
            whereClause = DbContract.IncidentResponders.INCIDENTID + " = ?";

            /*
            Delete all the responders associated with an incident so we don't have to bother with
            finding out which responders were removed and which were added.
             */
            db.delete(DbContract.IncidentResponders.TABLE, whereClause, idArg);

            //Now add all the responders
            for(int responderId : incident.getAssignedResponders()){
                ContentValues join  = new ContentValues();
                join.put(DbContract.IncidentResponders.INCIDENTID, incident.getId());
                join.put(DbContract.IncidentResponders.RESPONDERID, responderId);
                db.insert(DbContract.IncidentResponders.TABLE, SQLiteDatabase.CONFLICT_ABORT, join);
            }
            db.setTransactionSuccessful();
        }finally{
            db.endTransaction();
        }
        return incident;
    }
    //Util Functions

    /**
     * Creates an Incident object using the values in the current database cursor row.
     *
     * @param cursor the cursor positioned at an incident record
     * @return the Incident represented by the current row
     */
    private Incident getIncidentFromCursor(Cursor cursor){
        Incident result = new Incident(
                cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.Incidents.ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Incidents.TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Incidents.DESCRIPTION)),
                cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Incidents.LOCATION)),
                IncidentStatus.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Incidents.STATUS))),
                IncidentType.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Incidents.TYPE))),
                IncidentPriority.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Incidents.PRIORITY)))
        );
        String created = cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Incidents.CREATED));
        String updated = cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Incidents.UPDATED));
        if (created != null) result.setCreated(Instant.parse(created));
        if (updated != null) result.setUpdated(Instant.parse(updated));

        return result;
    }

    /**
     * Converts an Incident object into ContentValues for database operations.
     *
     * @param incident the incident to convert
     * @return ContentValues containing the incident's database fields
     */
    ContentValues getIncidentContentValues(Incident incident){
        ContentValues values = new ContentValues();
        values.put(DbContract.Incidents.TITLE, incident.getTitle());
        values.put(DbContract.Incidents.DESCRIPTION, incident.getDescription());
        values.put(DbContract.Incidents.LOCATION, incident.getLocation());
        values.put(DbContract.Incidents.TYPE, incident.getType().name());
        values.put(DbContract.Incidents.PRIORITY, incident.getPriority().name());
        values.put(DbContract.Incidents.STATUS, incident.getStatus().name());
        if (incident.getCreated() != null) values.put(DbContract.Incidents.CREATED, incident.getCreated().toString());
        if (incident.getUpdated() != null) values.put(DbContract.Incidents.UPDATED, incident.getUpdated().toString());
        return values;
    }
}