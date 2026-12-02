package com.example.emergencylink.objects;

import java.math.BigDecimal;

/**
 * Coordinate class used to store the full address, latitude and longitude for an address.
 */
public final class Coordinate {
    private final double latitude;
    private final double longitude;
    private final String address;


    public Coordinate(String latitude, String longitude, String address){
        this.latitude = Double.parseDouble(latitude);
        this.longitude = Double.parseDouble(longitude);
        this.address = address;
    }

    public Coordinate(double latitude, double longitude, String address){
        this.latitude = latitude;
        this.longitude = longitude;
        this.address = address;
    }

    public double getLatitude(){
        return this.latitude;
    }
    public double getLongitude(){
        return this.longitude;
    }
    public String getAddress(){return this.address;}
    @Override
    public String toString(){return this.address;}
    @Override
    public Coordinate clone(){
        return new Coordinate(this.latitude,this.longitude,this.address);
    }
}
