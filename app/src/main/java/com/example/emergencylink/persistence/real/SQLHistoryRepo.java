package com.example.emergencylink.persistence.real;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.emergencylink.objects.ActionType;
import com.example.emergencylink.objects.HistoryItem;
import com.example.emergencylink.persistence.interfaces.HistoryRepo;
import com.example.emergencylink.persistence.real.Converters.HistoryConverter;

import java.time.Instant;
import java.util.ArrayList;


/**
 * Implements history record storage and retrieval using an SQLite database.
 */
public class SQLHistoryRepo implements HistoryRepo {
    private AppDatabaseHelper dbHelper;

    /**
     * Creates the repository using the provided database helper.
     *
     * @param helper the helper used to access the database
     */
    public SQLHistoryRepo(AppDatabaseHelper helper){this.dbHelper = helper;}

    /**
     * Adds a history item to the database.
     *
     * @param historyItem the history item to store
     * @throws IllegalArgumentException if the history item is null
     */
    @Override
    public void add(HistoryItem historyItem) {
        if(historyItem ==null){
            throw new IllegalArgumentException("History Item must not be null");
        }

        SupportSQLiteDatabase db = dbHelper.getWritableDatabase();

        db.beginTransaction();

        try{
            ContentValues values = HistoryConverter.getContentValuesFromHistory(historyItem);
            db.insert(DbContract.History.TABLE, SQLiteDatabase.CONFLICT_ABORT, values);

            db.setTransactionSuccessful();
        }finally {
            db.endTransaction();
        }
    }

    /**
     * Retrieves all history records associated with an incident.
     *
     * @param incidentId the ID of the incident
     * @return a list of history items belonging to the incident
     */
    @Override
    public ArrayList<HistoryItem> getAllByIncidentId(int incidentId) {
        SupportSQLiteDatabase db = dbHelper.getReadableDatabase();
        ArrayList<HistoryItem> results = new ArrayList<>();
        String historyQuery =  "SELECT * FROM " +
                DbContract.History.TABLE +
                " WHERE " + DbContract.History.OBJECT_ID + " = ?";

        try(Cursor cursor = db.query(historyQuery, new String[]{String.valueOf(incidentId)})){
            if(cursor.moveToFirst()){
                do{
                    results.add(HistoryConverter.getHistoryItemFromCursor(cursor));
                }while(cursor.moveToNext());

            }
        }
        return results;
    }

}