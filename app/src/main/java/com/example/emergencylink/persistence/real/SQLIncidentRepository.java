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

    private static SQLIncidentRepository instance;
    private AppDatabaseHelper dbHelper;

    public static synchronized SQLIncidentRepository getInstance(Context context){
        if(instance ==null){
            instance = new SQLIncidentRepository(context);
        }
        return instance;
    }
    public Incident add(Incident incident) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int incidentId = -1;
        db.beginTransaction();
        try{
            ContentValues values = new ContentValues();
            values.put(DbContract.Incidents.TITLE, incident.getTitle());
            values.put(DbContract.Incidents.DESCRIPTION, incident.getDescription());
            values.put(DbContract.Incidents.LOCATION, incident.getLocation());
            values.put(DbContract.Incidents.TYPE, incident.getType().name());
            values.put(DbContract.Incidents.PRIORITY, incident.getPriority().name());
            values.put(DbContract.Incidents.STATUS, incident.getStatus().name());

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


    public Incident getById(int id) {
        Incident result = null;
        SQLiteDatabase db = dbHelper.getReadableDatabase();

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
        //Get incident
        String incidentQuery = "SELECT * FROM " +
                DbContract.Incidents.TABLE +
                " WHERE " + DbContract.Incidents.ID+ " = ?";


        try(Cursor cursor = db.rawQuery(incidentQuery,new String[]{String.valueOf(id)})){
            if(cursor.moveToFirst()){
                result = getIncidentFromCursor(cursor, usersList);
            }
        }


        return result;
    }


    public ArrayList<Incident> getAll() {
        HashMap<Integer, ArrayList<Integer>> respondersByIncident = new HashMap<>();
        ArrayList<Incident> incidents = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String responderQuery = "SELECT " +DbContract.IncidentResponders.RESPONDERID +
                ", " + DbContract.IncidentResponders.INCIDENTID +
                " FROM " + DbContract.IncidentResponders.TABLE;

        try(Cursor cursor = db.rawQuery(responderQuery, null)){
            if(cursor.moveToFirst()){
                do{

                    /**
                     * In this step we are using respondersByIncident to store a list of responders
                     * the key is the Incident ID and the List is the value.
                     * if the result at the key is null we create a new list, else we store our data.
                     */
                    int incidentId = cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.IncidentResponders.INCIDENTID));
                    int responderId = cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.IncidentResponders.RESPONDERID));
                    ArrayList<Integer> usersList = respondersByIncident.get(incidentId);
                    if(usersList == null){
                        usersList = new ArrayList<>();
                        respondersByIncident.put(incidentId, usersList);
                    }
                    usersList.add(responderId);
                }while(cursor.moveToNext());
            }
        }

        String incidentQuery = "SELECT * FROM " + DbContract.Incidents.TABLE;
        try(Cursor cursor = db.rawQuery(incidentQuery,null)){
            if(cursor.moveToFirst()){
                do{
                    ArrayList<Integer> responders =   respondersByIncident.get(cursor.getColumnIndexOrThrow(DbContract.Incidents.ID));
                    incidents.add(getIncidentFromCursor(cursor,responders));
                }while(cursor.moveToNext());
            }
        }

        return incidents;
    }


    public Incident update(Incident incident) {
        return null;
    }

    private SQLIncidentRepository(Context context){
        this.dbHelper = AppDatabaseHelper.getInstance(context);
    }

    private Incident getIncidentFromCursor(Cursor cursor, ArrayList<Integer> usersList){
         return new Incident(
                cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.Incidents.ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Incidents.TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Incidents.DESCRIPTION)),
                cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Incidents.LOCATION)),
                IncidentStatus.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Incidents.STATUS))),
                IncidentType.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Incidents.TYPE))),
                IncidentPriority.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Incidents.PRIORITY))),
                 usersList

        );
    }
}
