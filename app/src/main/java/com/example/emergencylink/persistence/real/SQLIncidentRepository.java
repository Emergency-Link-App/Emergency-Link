package com.example.emergencylink.persistence.real;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.persistence.interfaces.IncidentRepository;

import java.util.ArrayList;
import java.util.HashMap;

public class SQLIncidentRepository implements IncidentRepository {

    private AppDatabaseHelper dbHelper;

    public SQLIncidentRepository(AppDatabaseHelper helper){
        this.dbHelper = helper;
    }

    @Override
    public Incident add(Incident incident) {
        if(incident == null){
            throw new IllegalArgumentException("Incident must not be null");
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int incidentId = -1;
        db.beginTransaction();
        try{
            ContentValues values = getIncidentContentValues(incident);

            incidentId = (int)db.insertOrThrow(DbContract.Incidents.TABLE, null, values);

            for(int responderId : incident.getAssignedResponders()){
                ContentValues join = new ContentValues();
                join.put(DbContract.IncidentResponders.INCIDENTID, incidentId);
                join.put(DbContract.IncidentResponders.RESPONDERID, responderId);
                db.insertOrThrow(DbContract.IncidentResponders.TABLE, null, join);
            }
            db.setTransactionSuccessful();
        }finally{
            db.endTransaction();
        }
        incident.setId(incidentId);
        return incident;
    }

    @Override
    public Incident getById(int id) {
        Incident result = null;
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        //Get incident
        String incidentQuery = "SELECT * FROM " +
                DbContract.Incidents.TABLE +
                " WHERE " + DbContract.Incidents.ID+ " = ?";


        try(Cursor cursor = db.rawQuery(incidentQuery,new String[]{String.valueOf(id)})){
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
            try(Cursor cursor = db.rawQuery(usersQuery, new String[]{String.valueOf(id)})){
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

    @Override
    public ArrayList<Incident> getAll() {
        HashMap<Integer, ArrayList<Integer>> respondersByIncident = new HashMap<>();
        ArrayList<Incident> incidents = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String responderQuery = "SELECT " +DbContract.IncidentResponders.RESPONDERID +
                ", " + DbContract.IncidentResponders.INCIDENTID +
                " FROM " + DbContract.IncidentResponders.TABLE;

        //Get Incidents from DB
        String incidentQuery = "SELECT * FROM " + DbContract.Incidents.TABLE;
        try(Cursor cursor = db.rawQuery(incidentQuery,null)){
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
        try(Cursor cursor = db.rawQuery(responderQuery, null)){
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

    @Override
    public Incident update(Incident incident) {
        if(incident ==null){
            throw new IllegalArgumentException("Incident must not be null");
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        db.beginTransaction();
        try{
            ContentValues values = getIncidentContentValues(incident);
            String whereClause = DbContract.Incidents.ID + " = ?";
            String[] idArg = {String.valueOf(incident.getId())};
            int rows = db.update(DbContract.Incidents.TABLE,values,whereClause,idArg);

            if(rows ==0){
                return null;
            }

            whereClause = DbContract.IncidentResponders.INCIDENTID + " = ?";
            db.delete(DbContract.IncidentResponders.TABLE, whereClause, idArg);
            for(int responderId : incident.getAssignedResponders()){
                ContentValues join  = new ContentValues();
                join.put(DbContract.IncidentResponders.INCIDENTID, incident.getId());
                join.put(DbContract.IncidentResponders.RESPONDERID, responderId);
                db.insertOrThrow(DbContract.IncidentResponders.TABLE, null, join);
            }
            db.setTransactionSuccessful();
        }finally{
            db.endTransaction();
        }
        return incident;
    }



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
