package com.example.emergencylink.persistence.real;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteStatement;

import com.example.emergencylink.objects.Coordinate;
import com.example.emergencylink.persistence.interfaces.AddressRepository;
import com.example.emergencylink.persistence.real.Converters.AddressConverter;

import java.util.ArrayList;
import java.util.List;

public class SQLAddressRepository implements AddressRepository {
    private final AppDatabaseHelper dbHelper;
    public SQLAddressRepository(AppDatabaseHelper helper){
        this.dbHelper = helper;
    }


    public void addAll(ArrayList<Coordinate> coordinates){
        SupportSQLiteDatabase db = dbHelper.getWritableDatabase();

        db.beginTransaction();
        try{
            SupportSQLiteStatement statement = db.compileStatement("INSERT OR IGNORE INTO addresses(" +
                    DbContract.Addresses.ADDRESS +", "+
                    DbContract.Addresses.LATITUDE+ ", " + DbContract.Addresses.LONGITUDE +
                    ")  VALUES (?,?,?)");
            for(Coordinate coordinate : coordinates){
                statement.clearBindings();

                //The integers here match the position in the above statement.
                statement.bindString(1, coordinate.getAddress());
                statement.bindDouble(2, coordinate.getLatitude());
                statement.bindDouble(3, coordinate.getLongitude());
                statement.executeInsert();
            }
            db.setTransactionSuccessful();
        }finally{
            db.endTransaction();
        }
    }
    @Override
    public Coordinate getByFullAddress(String address) {
        SupportSQLiteDatabase db = dbHelper.getReadableDatabase();

        String addressQuery = "SELECT * FROM " +
                DbContract.Addresses.TABLE + " WHERE "
                + DbContract.Addresses.ADDRESS + " like ?";
        Coordinate result = null;
        try(Cursor cursor = db.query(addressQuery,new String[]{address.toUpperCase()})){
            if(cursor.moveToFirst()){
                result = AddressConverter.getCoordinateFromCursor(cursor);
            }
        }
        return result;
    }

    @Override
    public List<Coordinate> searchByAddress(String address, long limit) {
        List<Coordinate> results = new ArrayList<>();
        SupportSQLiteDatabase db = dbHelper.getReadableDatabase();
        //Use like here, it's case in-sensitive and functions like a contains.
        String addressQuery = "SELECT * FROM " +
                DbContract.Addresses.TABLE + " WHERE "
                + DbContract.Addresses.ADDRESS + " like ?";
        if(limit >0){
            addressQuery = addressQuery + " LIMIT " + limit;
        }

        try(Cursor cursor = db.query(addressQuery, new String[]{"%"+address.toUpperCase()+"%"})){
            if(cursor.moveToFirst()){
                do{
                    results.add(AddressConverter.getCoordinateFromCursor(cursor));
                }while(cursor.moveToNext());
            }
        }
        return results;
    }

    @Override
    public int countAll(){
        String query = "SELECT COUNT(*) FROM " + DbContract.Addresses.TABLE;
        SupportSQLiteDatabase db = dbHelper.getReadableDatabase();
        int result = 0;
        try(Cursor cursor = db.query(query)){
            if(cursor.moveToFirst()){

                //For SELECT COUNT queries position the result is stored at position 0.
                result= cursor.getInt(0);
            }
        }

        return result;
    }
}
