package com.example.emergencylink.persistence.real;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.widget.ArrayAdapter;

import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.persistence.interfaces.IncidentRepository;
import com.example.emergencylink.presentation.components.ResponderOption;

import java.util.ArrayList;
import java.util.List;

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
        return null;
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
        return null;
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
