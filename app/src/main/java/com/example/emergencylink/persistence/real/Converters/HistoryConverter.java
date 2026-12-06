package com.example.emergencylink.persistence.real.Converters;

import android.content.ContentValues;
import android.database.Cursor;

import com.example.emergencylink.objects.ActionType;
import com.example.emergencylink.objects.HistoryItem;
import com.example.emergencylink.persistence.real.DbContract;

import java.time.Instant;

public final class HistoryConverter {


    /**
     * Creates a HistoryItem from the current row of a database cursor.
     *
     * @param cursor the cursor positioned at the history record
     * @return the HistoryItem represented by the current row
     */
    public static HistoryItem getHistoryItemFromCursor(Cursor cursor) {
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
    public static ContentValues getContentValuesFromHistory(HistoryItem item){
        ContentValues values = new ContentValues();
        values.put(DbContract.History.TYPE, item.getType().name());
        values.put(DbContract.History.USER_ID, item.getUserId());
        values.put(DbContract.History.OBJECT_ID, item.getIncidentId());
        values.put(DbContract.History.DATE_TIME, item.getDateTime().toString());
        values.put(DbContract.History.DESCRIPTION, item.getDescription());

        return values;
    }
}
