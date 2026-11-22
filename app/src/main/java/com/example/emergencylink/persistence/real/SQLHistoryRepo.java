package com.example.emergencylink.persistence.real;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.emergencylink.objects.ActionType;
import com.example.emergencylink.objects.HistoryItem;
import com.example.emergencylink.persistence.interfaces.HistoryRepo;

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
            ContentValues values = getContentValuesFromHistory(historyItem);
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
                    results.add(getHistoryItemFromCursor(cursor));
                }while(cursor.moveToNext());

            }
        }
        return results;
    }

    /**
     * Creates a HistoryItem from the current row of a database cursor.
     *
     * @param cursor the cursor positioned at the history record
     * @return the HistoryItem represented by the current row
     */
    private HistoryItem getHistoryItemFromCursor(Cursor cursor) {
        ActionType type = ActionType.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.History.TYPE)));
        int userId = cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.History.USER_ID));
        int incidentId = cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.History.OBJECT_ID));
        Instant dateTime = Instant.parse(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.History.DATE_TIME)));
        String description = cursor.getString(cursor.getColumnIndexOrThrow(DbContract.History.DESCRIPTION));

        return new HistoryItem(type,userId,incidentId,dateTime,description);

    }

    /**
     * Converts a HistoryItem into ContentValues for database insertion.
     *
     * @param item the history item to convert
     * @return ContentValues containing the history item's data
     */
    private ContentValues getContentValuesFromHistory(HistoryItem item){
        ContentValues values = new ContentValues();
        values.put(DbContract.History.TYPE, item.getType().name());
        values.put(DbContract.History.USER_ID, item.getUserId());
        values.put(DbContract.History.OBJECT_ID, item.getIncidentId());
        values.put(DbContract.History.DATE_TIME, item.getDateTime().toString());
        values.put(DbContract.History.DESCRIPTION, item.getDescription());

        return values;
    }
}