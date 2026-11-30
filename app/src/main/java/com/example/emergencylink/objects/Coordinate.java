package com.example.emergencylink.objects;

/**
 * Coordinate class used to store the full address, latitude and longitude for an address.
 */
public final class Coordinate {
    private final String latitude;
    private final String longitude;
    private final String address;

    public Coordinate(String latitude, String longitude, String address){
        this.latitude = latitude;
        this.longitude = longitude;
        this.address = address;
    }

    public String getLatitude(){
        return this.latitude;
    }
    public String getLongitude(){
        return this.longitude;
    }
    public String getAddress(){return this.address;}
    @Override
    public String toString(){return this.address;}
}
