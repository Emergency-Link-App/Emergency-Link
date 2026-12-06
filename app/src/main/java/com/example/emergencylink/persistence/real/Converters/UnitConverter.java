package com.example.emergencylink.persistence.real.Converters;

import android.content.ContentValues;
import android.database.Cursor;

import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.persistence.real.DbContract;

public class UnitConverter {
    /**
     * Creates a Unit object using the values in the current database cursor row.
     *
     * @param cursor the cursor positioned at a unit record
     * @return the Unit represented by the current row
     */
    public static Unit getUnitFromCursor(Cursor cursor){
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.Unit.ID));
        String unitName = cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Unit.UNIT_NAME));
        IncidentType type = IncidentType.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Unit.UNIT_TYPE)));
        String location = cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Unit.ASSIGNED_LOCATION));
        CallStatus status = CallStatus.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Unit.CALL_STATUS)));
        boolean deleted = cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.Unit.DELETED)) == 1;
        Unit unit = new Unit(id,unitName,type,location,status);
        unit.setDeleted(deleted);
        return unit;
    }

    /**
     * Converts a Unit object into ContentValues for database insertion or updating.
     *
     * @param unit the unit whose values will be converted
     * @param isUpdated true if updating an existing unit, false if adding a new unit
     * @return ContentValues containing the unit's database fields
     */
    public static ContentValues getValuesFromUnit(Unit unit, boolean isUpdated){
        ContentValues values = new ContentValues();

        /*
         * InSQL we don't want to set the ID in the content values for new Incidents. Leaving it null
         * will give us the auto-incremented row numbers.
         */

        if(isUpdated){
            values.put(DbContract.Unit.ID, unit.getId());
        }

        values.put(DbContract.Unit.UNIT_NAME, unit.getUnitName());
        values.put(DbContract.Unit.UNIT_TYPE, unit.getUnitType().name());
        values.put(DbContract.Unit.ASSIGNED_LOCATION, unit.getAssignedLocation());
        values.put(DbContract.Unit.CALL_STATUS, unit.getCallStatus().name());
        values.put(DbContract.Unit.DELETED, unit.isDeleted() ? 1 : 0);
        return values;
    }
}
