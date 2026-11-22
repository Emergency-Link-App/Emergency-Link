package com.example.emergencylink.persistence.real;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.emergencylink.objects.Credential;
import com.example.emergencylink.persistence.interfaces.CredentialRepository;
import com.example.emergencylink.persistence.real.Converters.CredentialConverter;

/**
 * Implements credential storage and retrieval using an SQLite database.
 */
public class SQLCredentialRepository implements CredentialRepository {
    private AppDatabaseHelper dbHelper;

    /**
     * Creates the repository using the provided database helper.
     *
     * @param helper the helper used to access the database
     */
    public SQLCredentialRepository(AppDatabaseHelper helper){this.dbHelper = helper;}

    /**
     * Retrieves a credential associated with the given username.
     *
     * @param userName the username to search for
     * @return the matching credential, or null if none is found
     */
    @Override
    public Credential getCredentialByUserName(String userName) {
        SupportSQLiteDatabase db = dbHelper.getReadableDatabase();

        String credentialQuery = "SELECT * FROM " + DbContract.Credentials.TABLE+
                " WHERE "+DbContract.Credentials.USER_NAME + " =?";
        Credential result = null;
        try(Cursor cursor = db.query(credentialQuery, new String[]{userName})){
            if(cursor.moveToFirst()){
                result = CredentialConverter.getCredentialFromCursor(cursor);
            }
        }
        return result;

    }

    /**
     * Updates the stored credential matching the supplied username.
     *
     * @param credential the credential containing the updated information
     */
    @Override
    public void update(Credential credential){
        SupportSQLiteDatabase db = dbHelper.getWritableDatabase();

        String whereClause = DbContract.Credentials.USER_NAME+ " = ?";

        db.beginTransaction();
        try{
            ContentValues values = CredentialConverter.getContentValuesFromCredential(credential);
            db.update(DbContract.Credentials.TABLE,SQLiteDatabase.CONFLICT_NONE, values,whereClause,new String[]{credential.getUserName()});
            db.setTransactionSuccessful();
        }finally {
            db.endTransaction();
        }
    }

    /**
     * Deletes the credential associated with the given username.
     *
     * @param userName the username whose credential should be deleted
     */
    @Override
    public void deleteByUserName(String userName){
        SupportSQLiteDatabase db = dbHelper.getWritableDatabase();
        String whereClause = DbContract.Credentials.USER_NAME+ " = ?";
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
    /**
     * Changes the username associated with an existing credential.
     *
     * @param oldUsername the current username
     * @param newUserName the replacement username
     */
    @Override
    public void renameCredential(String oldUsername, String newUserName) {
        SupportSQLiteDatabase db = dbHelper.getWritableDatabase();
        String whereClause = DbContract.Credentials.USER_NAME+ " = ?";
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

    /**
     * Inserts a new credential into the database.
     *
     * @param credential the credential to insert
     */
    @Override
    public void add(Credential credential) {
        SupportSQLiteDatabase db = dbHelper.getWritableDatabase();

        db.beginTransaction();
        try{
            ContentValues values = CredentialConverter.getContentValuesFromCredential(credential);
            db.insert(DbContract.Credentials.TABLE, SQLiteDatabase.CONFLICT_ABORT,values);
            db.setTransactionSuccessful();
        }finally{
            db.endTransaction();
        }
    }



}