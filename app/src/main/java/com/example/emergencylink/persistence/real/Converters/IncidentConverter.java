package com.example.emergencylink.persistence.real.Converters;

import android.content.ContentValues;
import android.database.Cursor;

import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.persistence.real.DbContract;

import java.time.Instant;

public final class IncidentConverter {

    /**
     * Converts an Incident object into ContentValues for database operations.
     *
     * @param incident the incident to convert
     * @return ContentValues containing the incident's database fields
     */
    public static ContentValues getIncidentContentValues(Incident incident){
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
     * Creates an Incident object using the values in the current database cursor row.
     *
     * @param cursor the cursor positioned at an incident record
     * @return the Incident represented by the current row
     */
    public static Incident getIncidentFromCursor(Cursor cursor){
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
}
