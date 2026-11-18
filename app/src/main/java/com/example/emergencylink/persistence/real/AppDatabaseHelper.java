package com.example.emergencylink.persistence.real;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.VisibleForTesting;

/**
 * This class helps describe what happens when we instantiate a database, configure it, upgrade and create.
 */
public class AppDatabaseHelper extends SQLiteOpenHelper {

    private static AppDatabaseHelper instance;


    public static synchronized AppDatabaseHelper getInstance(Context context, String databaseName){
        if(instance==null){
            instance = new AppDatabaseHelper(context, databaseName);
        }
        return instance;
    }


    @Override
    public void onConfigure(SQLiteDatabase sqLiteDatabase){
        super.onConfigure(sqLiteDatabase);
        sqLiteDatabase.setForeignKeyConstraintsEnabled(true);
    }
    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        sqLiteDatabase.execSQL(DbContract.Incidents.CREATE_TABLE);
        sqLiteDatabase.execSQL(DbContract.IncidentResponders.CREATE_TABLE);
        sqLiteDatabase.execSQL(DbContract.Users.CREATE_TABLE);
        sqLiteDatabase.execSQL(DbContract.ResponderDetails.CREATE_TABLE);
        sqLiteDatabase.execSQL(DbContract.Credentials.CREATE_TABLE);
        sqLiteDatabase.execSQL(DbContract.History.CREATE_TABLE);
        sqLiteDatabase.execSQL(DbContract.Unit.CREATE_TABLE);
        sqLiteDatabase.execSQL(DbContract.UnitResponders.CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int oldVersion, int newVersion) {
        if (oldVersion != newVersion) {
            // Simplest implementation is to drop all old tables and recreate them
            sqLiteDatabase.execSQL(DbContract.History.DROP_TABLE);
            sqLiteDatabase.execSQL(DbContract.Credentials.DROP_TABLE);
            sqLiteDatabase.execSQL(DbContract.IncidentResponders.DROP_TABLE);
            sqLiteDatabase.execSQL(DbContract.Incidents.DROP_TABLE);
            sqLiteDatabase.execSQL(DbContract.ResponderDetails.DROP_TABLE);
            sqLiteDatabase.execSQL(DbContract.UnitResponders.DROP_TABLE);
            sqLiteDatabase.execSQL(DbContract.Unit.DROP_TABLE);
            sqLiteDatabase.execSQL(DbContract.Users.DROP_TABLE);
            onCreate(sqLiteDatabase);
        }
    }
    @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
    public AppDatabaseHelper(Context context, String databaseName){
        super(context, databaseName, null, DbContract.DATABASE_VERSION);
    }
}
