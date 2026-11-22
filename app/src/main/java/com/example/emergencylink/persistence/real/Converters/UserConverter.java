package com.example.emergencylink.persistence.real.Converters;

import android.content.ContentValues;
import android.database.Cursor;

import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.persistence.real.DbContract;

/**
 * Converts user data between database records and User objects.
 */
public final class UserConverter {
    private UserConverter(){}

    /**
     * Converts a User object into ContentValues for database operations.
     *
     * @param user the user to convert
     * @return ContentValues containing the user's basic information
     */
    public static ContentValues contentValuesFromUser(User user){
        ContentValues values = new ContentValues();
        values.put(DbContract.Users.FIRSTNAME, user.getFirstName());
        values.put(DbContract.Users.LASTNAME, user.getLastName());
        values.put(DbContract.Users.USERNAME, user.getUserName());
        values.put(DbContract.Users.USERTYPE, user.getUserType().name());
        return values;
    }

    /**
     * Converts a first responder's details into ContentValues.
     *
     * @param user the first responder whose details are being converted
     * @return ContentValues containing the responder's ID, call status, and incident type
     */
    public static ContentValues getResponderDetailsContentValues(User user){
        ContentValues values = new ContentValues();
        values.put(DbContract.ResponderDetails.USERID,user.getId());
        values.put(DbContract.ResponderDetails.CALL_STATUS, user.getCallStatus().name());
        values.put(DbContract.ResponderDetails.INCIDENT_TYPE, user.getIncidentType().name());
        return values;
    }

    /**
     * Creates a User object using data from a database cursor.
     * First responder details are also retrieved when the user has that role.
     *
     * @param cursor the cursor containing the user data
     * @return the User created from the cursor
     */
    public static User getUserFromCursor(Cursor cursor){
        UserType userType = UserType.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Users.USERTYPE)));
        CallStatus status = null;
        IncidentType incidentType = null;
        if(userType.equals(UserType.FirstResponder)){
            status =CallStatus.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.ResponderDetails.CALL_STATUS)));
            incidentType = IncidentType.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.ResponderDetails.INCIDENT_TYPE)));
        }
        return User.FromRecord(
                cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.Users.ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Users.FIRSTNAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Users.LASTNAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Users.USERNAME)),
                "",
                userType,
                status,
                incidentType
        );
    }


}