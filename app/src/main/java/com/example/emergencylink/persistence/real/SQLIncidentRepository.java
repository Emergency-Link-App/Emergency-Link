package com.example.emergencylink.persistence.real;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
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
     * @return the incident with its assigned database ID, or null if it could not be saved
     * @throws IllegalArgumentException if the incident is null
     */
    @Override
    public Incident add(Incident incident) {
        if (incident == null) throw new IllegalArgumentException("Incident must not be null");
        SupportSQLiteDatabase db = dbHelper.getWritableDatabase();
        int incidentId;
        db.beginTransaction();
        try{
            //Add the incident to the DB
            incidentId = (int)db.insert(DbContract.Incidents.TABLE, SQLiteDatabase.CONFLICT_ABORT,
                    getIncidentContentValues(incident));
            if (incidentId == -1) return null;
            insertUnits(db, incidentId, incident.getAssignedUnits());
            db.setTransactionSuccessful();
        } catch (SQLiteConstraintException e) {
            return null;   // e.g. a unit does not exist; nothing is saved
        }finally{
            db.endTransaction();
        }
        incident.setId(incidentId);
        return incident;
    }

    /**
     * Retrieves an incident by its ID.
     *
     * @param id the ID of the incident to retrieve
     * @return the matching incident, or null if it is not found
     */
    @Override
    public Incident getById(int id) {
        SupportSQLiteDatabase db = dbHelper.getReadableDatabase();
        Incident result;
        String sql = "SELECT * FROM " + DbContract.Incidents.TABLE
                + " WHERE " + DbContract.Incidents.ID + " = ?";
        try (Cursor cursor = db.query(sql, new String[]{String.valueOf(id)})) {
            if (!cursor.moveToFirst()) return null;
            result = getIncidentFromCursor(cursor);
        }

        ArrayList<Integer> units = new ArrayList<>();
        String unitSql = "SELECT " + DbContract.IncidentUnits.UNIT_ID
                + " FROM " + DbContract.IncidentUnits.TABLE
                + " WHERE " + DbContract.IncidentUnits.INCIDENT_ID + " = ?"
                + " ORDER BY " + DbContract.IncidentUnits.UNIT_ID;
        try (Cursor cursor = db.query(unitSql, new String[]{String.valueOf(id)})) {
            if (cursor.moveToFirst()) {
                do {
                    units.add(cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.IncidentUnits.UNIT_ID)));
                } while (cursor.moveToNext());
            }
        }
        result.replaceAssignedUnits(units);
        return result;
    }

    /**
     * Retrieves all incidents from the database.
     *
     * @return an ArrayList containing all stored incidents
     */
    @Override
    public ArrayList<Incident> getAll() {
        SupportSQLiteDatabase db = dbHelper.getReadableDatabase();
        ArrayList<Incident> incidents = new ArrayList<>();
        try (Cursor cursor = db.query("SELECT * FROM " + DbContract.Incidents.TABLE)) {
            if (cursor.moveToFirst()) {
                do {
                    incidents.add(getIncidentFromCursor(cursor));
                } while (cursor.moveToNext());
            }
        }

        // One query for every assignment, grouped by incident.
        HashMap<Integer, ArrayList<Integer>> unitsByIncident = new HashMap<>();
        String unitSql = "SELECT " + DbContract.IncidentUnits.INCIDENT_ID + ", " + DbContract.IncidentUnits.UNIT_ID
                + " FROM " + DbContract.IncidentUnits.TABLE
                + " ORDER BY " + DbContract.IncidentUnits.UNIT_ID;
        try (Cursor cursor = db.query(unitSql)) {
            if (cursor.moveToFirst()) {
                do {
                    int incidentId = cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.IncidentUnits.INCIDENT_ID));
                    int unitId = cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.IncidentUnits.UNIT_ID));
                    unitsByIncident.computeIfAbsent(incidentId, k -> new ArrayList<>()).add(unitId);
                } while (cursor.moveToNext());
            }
        }
        for (Incident incident : incidents) {
            incident.replaceAssignedUnits(unitsByIncident.get(incident.getId()));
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
        if (query.getAssignedUnitId() != Incident.NO_UNIT) {
            where.add(DbContract.Incidents.ID + " IN (SELECT " + DbContract.IncidentUnits.INCIDENT_ID
                    + " FROM " + DbContract.IncidentUnits.TABLE
                    + " WHERE " + DbContract.IncidentUnits.UNIT_ID + " = ?)");
            args.add(String.valueOf(query.getAssignedUnitId()));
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
            if (cursor.moveToFirst()) {
                do {ids.add(cursor.getInt(0));} while (cursor.moveToNext());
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
     * Updates an existing incident.
     *
     * @param incident the incident containing the updated information
     * @return the updated incident, or null if no incident with its ID exists
     * @throws IllegalArgumentException if the incident is null
     */
    @Override
    public Incident update(Incident incident) {
        if(incident == null) throw new IllegalArgumentException("Incident must not be null");
        SupportSQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try{
            String[] idArg = {String.valueOf(incident.getId())};
            int rows = db.update(DbContract.Incidents.TABLE, SQLiteDatabase.CONFLICT_NONE,
                    getIncidentContentValues(incident), DbContract.Incidents.ID + " = ?", idArg);
            if(rows == 0) return null;   // no such incident

            // Replacing all assignments, so there is no need to work out which were added or removed.
            db.delete(DbContract.IncidentUnits.TABLE, DbContract.IncidentUnits.INCIDENT_ID + " = ?", idArg);
            insertUnits(db, incident.getId(), incident.getAssignedUnits());
            db.setTransactionSuccessful();
        } catch (SQLiteConstraintException e) {
            return null;       // e.g. a unit does not exist; rolled back
        } finally {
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

    /**
     * Saves the unit assignments of an incident. Must be called inside a transaction.
     * @param db the open database
     * @param incidentId the saved incident's id
     * @param unitIds ids of the units assigned to it
     * @throws SQLiteConstraintException if a unit does not exist
     */
    private void insertUnits(SupportSQLiteDatabase db, int incidentId, List<Integer> unitIds) {
        for (int unitId : unitIds) {
            ContentValues join = new ContentValues();
            join.put(DbContract.IncidentUnits.INCIDENT_ID, incidentId);
            join.put(DbContract.IncidentUnits.UNIT_ID, unitId);
            db.insert(DbContract.IncidentUnits.TABLE, SQLiteDatabase.CONFLICT_ABORT, join);
        }
    }
}