package com.example.emergencylink.persistence.real;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class AppDatabaseHelper extends SQLiteOpenHelper {

    private static AppDatabaseHelper instance;


    public static synchronized AppDatabaseHelper getInstance(Context context){
        if(instance==null){
            instance = new AppDatabaseHelper(context);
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
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int oldVersion, int newVersion) {
        if (oldVersion != newVersion) {
            // Simplest implementation is to drop all old tables and recreate them
            sqLiteDatabase.execSQL(DbContract.Incidents.DROP_TABLE);
            sqLiteDatabase.execSQL(DbContract.IncidentResponders.DROP_TABLE);
            onCreate(sqLiteDatabase);
        }
    }

    private AppDatabaseHelper(Context context){
        super(context, DbContract.DATABASE_NAME, null, DbContract.DATABASE_VERSION);
    }
}
