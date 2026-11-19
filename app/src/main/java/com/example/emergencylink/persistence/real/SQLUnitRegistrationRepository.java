package com.example.emergencylink.persistence.real;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.persistence.interfaces.UnitRegistrationRepository;

import java.util.ArrayList;
import java.util.HashMap;

public class SQLUnitRegistrationRepository implements UnitRegistrationRepository {
    private AppDatabaseHelper dbHelper;

    public SQLUnitRegistrationRepository(AppDatabaseHelper dbHelper){
        this.dbHelper = dbHelper;
    }

    @Override
    public Unit add(Unit unit) {
        if(unit == null){
            throw new IllegalArgumentException("Unit must not be null");
        }
        SupportSQLiteDatabase db = dbHelper.getWritableDatabase();
        int unitID = 0;
        //Begin transaction so failures will roll back.
        db.beginTransaction();
        try {
            ContentValues values = getValuesFromUnit(unit,false);

            unitID = (int)db.insert(DbContract.Unit.TABLE,SQLiteDatabase.CONFLICT_ABORT, values);

            for(int responder: unit.getAssignedResponders()){
                    ContentValues contentValues = new ContentValues();
                    contentValues.put(DbContract.UnitResponders.RESPONDER_ID,responder);
                    contentValues.put(DbContract.UnitResponders.UNIT_ID, unitID);
                    db.insert(DbContract.UnitResponders.TABLE, SQLiteDatabase.CONFLICT_ABORT,contentValues);
            }


            //set Transaction successful so it will save data
            db.setTransactionSuccessful();
        }finally{
            db.endTransaction();
        }
        //set unitId that was returned from the repo.
        unit.setId(unitID);
        return unit;
    }

    @Override
    public Unit getById(int id) {
        SupportSQLiteDatabase db = dbHelper.getReadableDatabase();
        Unit result = null;
        String unitQuery = "SELECT * FROM " + DbContract.Unit.TABLE
                + " WHERE "
                + DbContract.Unit.ID + " = ?";
        try(Cursor cursor = db.query(unitQuery, new String[]{String.valueOf(id)})){
            if(cursor.moveToFirst()){
                result = getUnitFromCursor(cursor);
            }
        }
        if(result != null){
            String respondersQuery  = "SELECT * FROM " +DbContract.UnitResponders.TABLE+
                    " WHERE " + DbContract.UnitResponders.UNIT_ID + " = ?";
            ArrayList<Integer> responders = new ArrayList<>();
            try(Cursor cursor = db.query(respondersQuery, new String[]{String.valueOf(id)})){
                if(cursor.moveToFirst()){
                    do{
                        int responderId = cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.UnitResponders.RESPONDER_ID));
                        responders.add(responderId);
                    }while(cursor.moveToNext());
                }
            }
            result.addAssignedResponders(responders);
        }

        return result;
    }

    @Override
    public ArrayList<Unit> getAll() {
        SupportSQLiteDatabase db = dbHelper.getReadableDatabase();
        HashMap<Integer, ArrayList<Integer>> respondersByUnit = new HashMap<>();
        ArrayList<Unit> units = new ArrayList<>();

        //Get units and add the Id and a new ArrayList to the hashmap.
        String unitQuery = "SELECT * FROM " + DbContract.Unit.TABLE;
        try(Cursor cursor = db.query(unitQuery)){
            if(cursor.moveToFirst()){
                do{
                    Unit result = getUnitFromCursor(cursor);
                    units.add(result);
                    respondersByUnit.put(result.getId(), new ArrayList<>());
                }while(cursor.moveToNext());
            }
        }

        //get responders and store them in a hashmap grouping by unit id.
        if(!units.isEmpty()){
            String respondersQuery  = "SELECT * FROM " +DbContract.UnitResponders.TABLE;
            try(Cursor cursor = db.query(respondersQuery)){
                if(cursor.moveToFirst()){
                    do{
                        int responderId = cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.UnitResponders.RESPONDER_ID));
                        int unitId = cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.UnitResponders.UNIT_ID));

                        ArrayList<Integer> responders = respondersByUnit.get(unitId);
                        if(responders !=null){
                            responders.add(responderId);
                        }else{
                            throw new IllegalStateException("DB Contains first responder (" +responderId+") for " +
                                    "Unit (" + unitId +") that does not exist" );
                        }

                    }while(cursor.moveToNext());
                }
            }
        }

        //Add the responders to their unit.
        for(Unit unit: units){
            unit.addAssignedResponders(respondersByUnit.get(unit.getId()));
        }
        return units;
    }

    @Override
    public Unit update(Unit unit) {
        if(unit == null){
            throw new IllegalArgumentException("Unit must not be null");
        }
        SupportSQLiteDatabase db = dbHelper.getWritableDatabase();

        //Begin transaction so failures will roll back.
        db.beginTransaction();
        try{
            ContentValues values = getValuesFromUnit(unit,true);
            String whereClause = DbContract.Unit.ID +" = ?";
            String[] idArg = {String.valueOf(unit.getId())};
            int rows = db.update(DbContract.Unit.TABLE, SQLiteDatabase.CONFLICT_NONE, values, whereClause, idArg);

            if(rows == 0){
                throw new IllegalArgumentException("Unit could not be updated, unit does not exist in repository");
            }

            whereClause = DbContract.UnitResponders.UNIT_ID + " = ?";

            db.delete(DbContract.UnitResponders.TABLE, whereClause, idArg);

            for(int responderId : unit.getAssignedResponders()){
                ContentValues responders = new ContentValues();
                responders.put(DbContract.UnitResponders.UNIT_ID, unit.getId());
                responders.put(DbContract.UnitResponders.RESPONDER_ID, responderId);
                db.insert(DbContract.UnitResponders.TABLE,  SQLiteDatabase.CONFLICT_ABORT, responders);
            }
            db.setTransactionSuccessful();
        }finally{
            db.endTransaction();
        }

        return unit;
    }

    private Unit getUnitFromCursor(Cursor cursor){
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.Unit.ID));
            String unitName = cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Unit.UNIT_NAME));
            IncidentType type = IncidentType.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Unit.UNIT_TYPE)));
            String location = cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Unit.ASSIGNED_LOCATION));
            return new Unit(id,unitName,type,location);

    }

    /**
     *
     * @param unit the unit that we need to get values for
     * @param isUpdated True if updating an existing unit, false for new units.
     * @return
     */
    private ContentValues getValuesFromUnit(Unit unit, boolean isUpdated){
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
        return values;
    }
}
