package com.example.emergencylink.persistence.real.Converters;

import android.content.ContentValues;
import android.database.Cursor;

import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.persistence.real.DbContract;

public final class UserConverter {
    private UserConverter(){}
    public static ContentValues contentValuesFromUser(User user){
        ContentValues values = new ContentValues();
        values.put(DbContract.Users.FIRSTNAME, user.getFirstName());
        values.put(DbContract.Users.LASTNAME, user.getLastName());
        values.put(DbContract.Users.USERNAME, user.getUserName());
        values.put(DbContract.Users.USERTYPE, user.getUserType().name());
        return values;
    }
    public static ContentValues getResponderDetailsContentValues(User user){
        ContentValues values = new ContentValues();
        values.put(DbContract.ResponderDetails.USERID,user.getId());
        values.put(DbContract.ResponderDetails.CALL_STATUS, user.getCallStatus().name());
        values.put(DbContract.ResponderDetails.INCIDENT_TYPE, user.getIncidentType().name());
        return values;
    }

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
