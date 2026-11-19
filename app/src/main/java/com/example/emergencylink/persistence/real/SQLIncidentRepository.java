package com.example.emergencylink.persistence.real;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.persistence.interfaces.IncidentRepository;
import com.example.emergencylink.persistence.query.IncidentQuery;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

/**
 * This is the IncidentRepository that makes use of SQL, used for production releases.
 */
public class SQLIncidentRepository implements IncidentRepository {

    private AppDatabaseHelper dbHelper;

    //Constructor requires a DBHelper
    public SQLIncidentRepository(AppDatabaseHelper helper){
        this.dbHelper = helper;
    }

    /**
     * Add an incident to the SQLRepo. returns an updated incident with the correct id.
     *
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
     *
     * Retrieves an incident by ID from the SQL repo. ID must be greater than 0.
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
     * Returns all incidents from the repository as an arraylist.
     *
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

    //TODO implement this
    @Override
    public List<Incident> find(IncidentQuery query) {
        return Collections.emptyList();
    }

    //TODO implement this
    @Override
    public List<Incident> findByUserID(int id, Integer limit) {
        return Collections.emptyList();
    }

    /**
     * Update an existing Incident in the DB. Must pass an incident object that has a matching ID.
     *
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
     * util function used for getting an incident from a cursor during a db transaction.
     */
    private Incident getIncidentFromCursor(Cursor cursor){
         return new Incident(
                cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.Incidents.ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Incidents.TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Incidents.DESCRIPTION)),
                cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Incidents.LOCATION)),
                IncidentStatus.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Incidents.STATUS))),
                IncidentType.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Incidents.TYPE))),
                IncidentPriority.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Incidents.PRIORITY)))
        );
    }
    /**
    * Provide an incident to get the content values for sql queries.
     */
    ContentValues getIncidentContentValues(Incident incident){
        ContentValues values = new ContentValues();
        values.put(DbContract.Incidents.TITLE, incident.getTitle());
        values.put(DbContract.Incidents.DESCRIPTION, incident.getDescription());
        values.put(DbContract.Incidents.LOCATION, incident.getLocation());
        values.put(DbContract.Incidents.TYPE, incident.getType().name());
        values.put(DbContract.Incidents.PRIORITY, incident.getPriority().name());
        values.put(DbContract.Incidents.STATUS, incident.getStatus().name());
        return values;
    }
}
