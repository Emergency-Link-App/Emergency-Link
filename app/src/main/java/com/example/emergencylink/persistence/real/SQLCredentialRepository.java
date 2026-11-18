package com.example.emergencylink.persistence.real;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.emergencylink.objects.Credential;
import com.example.emergencylink.persistence.interfaces.CredentialRepository;

public class SQLCredentialRepository implements CredentialRepository {
    private AppDatabaseHelper dbHelper;

    public SQLCredentialRepository(AppDatabaseHelper helper){this.dbHelper = helper;}

    @Override
    public Credential getCredentialByUserName(String userName) {
        SupportSQLiteDatabase db = dbHelper.getReadableDatabase();

        String credentialQuery = "SELECT * FROM " + DbContract.Credentials.TABLE+
                " WHERE "+DbContract.Credentials.USER_NAME + " =?";
        Credential result = null;
        try(Cursor cursor = db.query(credentialQuery, new String[]{userName})){
            if(cursor.moveToFirst()){
                result = getCredentialFromCursor(cursor);
            }
        }
        return result;

    }

    @Override
    public void add(Credential credential) {
        SupportSQLiteDatabase db = dbHelper.getWritableDatabase();

        db.beginTransaction();
        try{
            ContentValues values = getContentValuesFromCredential(credential);
            db.insert(DbContract.Credentials.TABLE, SQLiteDatabase.CONFLICT_ABORT,values);
            db.setTransactionSuccessful();
        }finally{
            db.endTransaction();
        }
    }

    private Credential getCredentialFromCursor(Cursor cursor){
        String password = cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Credentials.PASSWORD));
        String username = cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Credentials.USER_NAME));
        String salt = cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Credentials.SALT));

        return new Credential(username,password, salt);
    }
    private ContentValues getContentValuesFromCredential(Credential credential){
        ContentValues values = new ContentValues();
        values.put(DbContract.Credentials.USER_NAME, credential.getUserName());
        values.put(DbContract.Credentials.PASSWORD, credential.getPassword());
        values.put(DbContract.Credentials.SALT, credential.getSalt());
        return values;
    }
}
