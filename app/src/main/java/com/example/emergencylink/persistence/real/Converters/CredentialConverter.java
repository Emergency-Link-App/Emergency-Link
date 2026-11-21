package com.example.emergencylink.persistence.real.Converters;

import android.content.ContentValues;
import android.database.Cursor;

import com.example.emergencylink.objects.Credential;
import com.example.emergencylink.persistence.real.DbContract;

public final class CredentialConverter {
    private CredentialConverter(){}

    public static Credential getCredentialFromCursor(Cursor cursor){
        String password = cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Credentials.PASSWORD));
        String username = cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Credentials.USER_NAME));
        String salt = cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Credentials.SALT));

        return new Credential(username,password, salt);
    }

    public static ContentValues getContentValuesFromCredential(Credential credential){
        ContentValues values = new ContentValues();
        values.put(DbContract.Credentials.USER_NAME, credential.getUserName());
        values.put(DbContract.Credentials.PASSWORD, credential.getPassword());
        values.put(DbContract.Credentials.SALT, credential.getSalt());
        return values;
    }
}
