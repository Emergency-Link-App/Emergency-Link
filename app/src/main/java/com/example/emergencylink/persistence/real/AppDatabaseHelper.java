package com.example.emergencylink.persistence.real;

import android.content.Context;
import androidx.annotation.VisibleForTesting;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory;

/**
 * Manages database creation, configuration, access, and upgrades.
 * Uses a singleton instance to provide access to the application database.
 */
public class AppDatabaseHelper{

    private static AppDatabaseHelper instance;
    private final SupportSQLiteOpenHelper helper;

    /**
     * Returns the shared database helper instance.
     *
     * @param context the application context
     * @param databaseName the name of the database
     * @return the shared AppDatabaseHelper instance
     */
    public static synchronized AppDatabaseHelper getInstance(Context context, String databaseName){
        if(instance ==null){
            instance = new AppDatabaseHelper(context,databaseName);
        }

        return instance;
    }

    /**
     * Initializes the database helper and configures its callback.
     *
     * @param context the context used to create the database
     * @param databaseName the name of the database
     */
    @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
    public AppDatabaseHelper(Context context, String databaseName){
        SupportSQLiteOpenHelper.Configuration config =
                SupportSQLiteOpenHelper.Configuration.builder(context)
                        .name(databaseName)
                        .callback(new Callback())
                        .build();
        helper = new FrameworkSQLiteOpenHelperFactory().create(config);
    }

    /** @return the writable database instance */
    public SupportSQLiteDatabase getWritableDatabase(){return helper.getWritableDatabase();}

    /** @return the readable database instance */
    public SupportSQLiteDatabase getReadableDatabase(){return helper.getReadableDatabase();}

    /** Closes the database helper. */
    public void close(){helper.close();}


    /**
     * Handles database configuration, creation, and upgrades.
     */
    public static class Callback extends SupportSQLiteOpenHelper.Callback{

        Callback() { super(DbContract.DATABASE_VERSION); }

        /**
         * Configures database settings before use.
         * Enables foreign key constraints.
         *
         * @param db the database being configured
         */
        @Override
        public void onConfigure(SupportSQLiteDatabase db){
            db.setForeignKeyConstraintsEnabled(true);
        }

        /**
         * Creates all database tables when the database is first created.
         *
         * @param db the database being created
         */
        @Override
        public void onCreate(SupportSQLiteDatabase db) {
            db.execSQL(DbContract.Incidents.CREATE_TABLE);
            db.execSQL(DbContract.Users.CREATE_TABLE);
            db.execSQL(DbContract.ResponderDetails.CREATE_TABLE);
            db.execSQL(DbContract.Credentials.CREATE_TABLE);
            db.execSQL(DbContract.History.CREATE_TABLE);
            db.execSQL(DbContract.Unit.CREATE_TABLE);
            db.execSQL(DbContract.UnitResponders.CREATE_TABLE);
            db.execSQL(DbContract.Addresses.CREATE_TABLE);
            db.execSQL(DbContract.IncidentUnits.CREATE_TABLE);
        }

        /**
         * Handles database version changes by dropping the existing tables
         * and recreating them.
         *
         * @param db the database being upgraded
         * @param oldVersion the previous database version
         * @param newVersion the new database version
         */
        @Override
        public void onUpgrade(SupportSQLiteDatabase db, int oldVersion, int newVersion) {
            if (oldVersion != newVersion) {
                // Simplest implementation is to drop all old tables and recreate them
                db.execSQL(DbContract.History.DROP_TABLE);
                db.execSQL(DbContract.Credentials.DROP_TABLE);
                db.execSQL(DbContract.IncidentUnits.DROP_TABLE);
                db.execSQL(DbContract.IncidentResponders.DROP_TABLE);
                db.execSQL(DbContract.Incidents.DROP_TABLE);
                db.execSQL(DbContract.ResponderDetails.DROP_TABLE);
                db.execSQL(DbContract.UnitResponders.DROP_TABLE);
                db.execSQL(DbContract.Unit.DROP_TABLE);
                db.execSQL(DbContract.Users.DROP_TABLE);
                db.execSQL(DbContract.Addresses.DROP_TABLE);
                onCreate(db);
            }
        }
    }
}