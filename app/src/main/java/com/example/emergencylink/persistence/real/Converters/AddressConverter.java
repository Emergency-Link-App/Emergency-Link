package com.example.emergencylink.persistence.real.Converters;

import android.content.ContentValues;
import android.database.Cursor;

import com.example.emergencylink.objects.Coordinate;
import com.example.emergencylink.persistence.real.DbContract;

public class AddressConverter {

    public static Coordinate getCoordinateFromCursor(Cursor cursor){
        double longitude = cursor.getDouble(cursor.getColumnIndexOrThrow(DbContract.Addresses.LONGITUDE));
        double latitude = cursor.getDouble(cursor.getColumnIndexOrThrow(DbContract.Addresses.LATITUDE));
        String address = cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Addresses.ADDRESS));
        return new Coordinate(latitude,longitude,address);
    }

    public static ContentValues getContentValuesFromCoordinate(Coordinate coordinate){
        ContentValues values = new ContentValues();
        values.put(DbContract.Addresses.ADDRESS, coordinate.getAddress());
        values.put(DbContract.Addresses.LATITUDE, coordinate.getLatitude());
        values.put(DbContract.Addresses.LONGITUDE, coordinate.getLongitude());

        return values;
    }
}
