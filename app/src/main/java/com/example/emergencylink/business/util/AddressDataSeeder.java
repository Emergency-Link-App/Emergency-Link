package com.example.emergencylink.business.util;

import android.content.Context;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.business.services.AddressService;
import com.example.emergencylink.objects.Coordinate;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;

public class AddressDataSeeder {
    private static final String ADDRESS_FILE = "addresses.csv";
    private static final int BATCH_SIZE = 2000;//Size of batches to save addresses.
    private static final int LATITUDE_POS = 0;
    private static final int LONGITUDE_POS = 1;
    private static final int ADDRESS_POS = 2;

    /**
     * Used to seed data when the SQL database is in use. Do not use this for stubs or testing.
     * @param addressService
     * @param context
     */
    public static void seedIfEmpty(AddressService addressService, Context context){
        if(addressService.countAll() ==0){
            seedAddresses(addressService, context);
        }
    }

    private static void seedAddresses(AddressService service, Context context){
        ArrayList<Coordinate> coordinates = new ArrayList<>();
        try (InputStream is = context.getApplicationContext().getAssets().open(ADDRESS_FILE)){
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            int count =0;
            //skip header in csv.
            String line = br.readLine();
            while((line = br.readLine())!=null){

                //Clean up parentheses and quotations that aren't needed from addresses csv.
                line = line.replaceAll("[\"()]","");

                //Split should create 3 tokens for lat, long, address.
                String[] tokens = line.split(",");
                double latitude = Double.parseDouble(tokens[LATITUDE_POS].trim());
                double longitude = Double.parseDouble(tokens[LONGITUDE_POS].trim());
                String address = tokens[ADDRESS_POS].trim();

                coordinates.add(new Coordinate(latitude, longitude, address));

                /*
                  We batch the inserts so we can insert all the data. Once batch is processes create
                  a new arraylist. Don't clear it because we may clear it before the DB is done with it.
                 */
                if(++count == BATCH_SIZE){
                    service.addAll(coordinates);
                    coordinates = new ArrayList<>();

                    //reset count;
                    count =0;
                }
            }
            if(!coordinates.isEmpty()){
                service.addAll(coordinates);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        //Add all to the DB once we have everything.

    }
}
