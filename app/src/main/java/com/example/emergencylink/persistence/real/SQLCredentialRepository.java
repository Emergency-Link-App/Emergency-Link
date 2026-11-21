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
    public void update(Credential credential){
        SupportSQLiteDatabase db = dbHelper.getWritableDatabase();

        String whereClause = DbContract.Credentials.USER_NAME + " = ?";

        db.beginTransaction();
        try{
            ContentValues values = getContentValuesFromCredential(credential);
            db.update(DbContract.Credentials.TABLE,SQLiteDatabase.CONFLICT_NONE, values,whereClause,new String[]{credential.getUserName()});
            db.setTransactionSuccessful();
        }finally {
            db.endTransaction();
        }
    }

    @Override
    public void deleteByUserName(String userName){
        SupportSQLiteDatabase db = dbHelper.getWritableDatabase();
        String whereClause = DbContract.Credentials.USER_NAME + " = ?";
        db.beginTransaction();
        try{
            db.delete(DbContract.Credentials.TABLE,whereClause, new String[]{userName});
            db.setTransactionSuccessful();
        }finally {
            db.endTransaction();
        }
    }

    /*
    * This only here because we need it for the StubCredentialRepository for this. The foreign key and update on cascade
    * should handle this for us. Anyway, we implement it in case someone accidentally removes the cascade.
     */
    @Override
    public void renameCredential(String oldUsername, String newUserName) {
        SupportSQLiteDatabase db = dbHelper.getWritableDatabase();
        String whereClause = DbContract.Credentials.USER_NAME + " = ?";
        ContentValues values = new ContentValues();
        values.put(DbContract.Credentials.USER_NAME, newUserName);

        db.beginTransaction();
        try{
            db.update(DbContract.Credentials.TABLE, SQLiteDatabase.CONFLICT_NONE,values,whereClause,new String[]{oldUsername});

            db.setTransactionSuccessful();
        }finally {
            db.endTransaction();
        }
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
