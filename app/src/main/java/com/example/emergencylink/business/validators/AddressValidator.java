package com.example.emergencylink.business.validators;

import com.example.emergencylink.Exceptions.InvalidAddressException;
import com.example.emergencylink.business.util.Strings;
import com.example.emergencylink.objects.Coordinate;

import java.util.ArrayList;
import java.util.List;

public class AddressValidator extends Validator<Coordinate> {

    public AddressValidator(){super(InvalidAddressException::new);}

    @Override
    public List<String> validate(Coordinate coordinate){
        if(coordinate==null){
            throw new IllegalArgumentException("Coordinate must not be null");
        }
        List<String> errors = new ArrayList<>();
        if(coordinate.getLatitude() >90.0 || coordinate.getLatitude() < -90.0){
            errors.add("Coordinate value not in range. Must be between -90 to 90.");
        }
        if(coordinate.getLongitude()>180.0 || coordinate.getLongitude() < -180 ){
            errors.add("Longitude value not in range. Must be between -180 to 180");
        }
        if(Strings.isBlank(coordinate.getAddress())){
            errors.add("Address must not be blank");
        }
        return errors;

    }
}
