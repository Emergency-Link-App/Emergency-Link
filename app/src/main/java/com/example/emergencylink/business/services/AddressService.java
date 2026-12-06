package com.example.emergencylink.business.services;

import com.example.emergencylink.business.util.Strings;
import com.example.emergencylink.business.validators.AddressValidator;
import com.example.emergencylink.objects.Coordinate;
import com.example.emergencylink.persistence.interfaces.AddressRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * The purpose of the address service to convert known addresses to their GPS Coordinates.
 */
public class AddressService {
    private final AddressRepository addressRepository;
    public static final long MINIMUM_LENGTH = 2;
    private final AddressValidator validator;
    public AddressService(AddressRepository addressRepository){
        this.addressRepository = addressRepository;
         validator = new AddressValidator();
    }

    /**
     * Specifically creating this for AutoComplete Adapter, return empty array lists instead of throwing exceptions.
     * Throwing exceptions will be unnecessarily difficult for something that is just a background process;
     * @param input
     * @param limit
     * @return
     */
    public List<Coordinate> suggest(String input, long limit){

        //Not throwing exceptions here
        if(Strings.isBlank(input)){return new ArrayList<>();}
        if(limit <1){return new ArrayList<>();}

        //return empty array list if less than 2 characters so we don't waste time.
        if(input.trim().length()<MINIMUM_LENGTH){return new ArrayList<>();}

        return this.addressRepository.searchByAddress(input.trim().toUpperCase(),limit);

    }

    public int countAll(){
        return addressRepository.countAll();
    }

    /**
     * Looks up the coordinates for an exact address (case-insensitive).
     * @param address full address, e.g. "300 PORTAGE AVE"
     * @return the matching coordinate, or null if blank or not a known address
     */
    public Coordinate findByAddress(String address){
        if(Strings.isBlank(address)){return null;}
        return this.addressRepository.getByFullAddress(address.trim());
    }

    public void addAll(ArrayList<Coordinate> coordinates){

        for(Coordinate coordinate : coordinates){
            validator.validateOrThrow(coordinate);
        }
        addressRepository.addAll(coordinates);
    }
}
