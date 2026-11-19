package com.example.emergencylink.Exceptions;

import java.util.ArrayList;
import java.util.List;

/**
 * Exception factory class.
 * Extends the regular exceptions class hence can throw Exceptions
 * Gathers all the errors from a validation into a list of strings that can easily be accessed
 * Access list of error messages with getErrors()
 * use regular Exception.getMessage() to get all errors in one string
 */
public abstract class ValidationException extends RuntimeException{

    public static final String DELIMITER = ";";
    private final List<String> errors;      //list of error messages
    protected ValidationException(List<String> errors){

        //join all the error messages using ; as a delimiter and pass that to Exception class
        super(String.join(DELIMITER, errors));

        //pass those error strings to the errors list of this instance to be accessed later
        this.errors = new ArrayList<>(errors);
    }

    //getter
    public List<String> getErrors(){return errors;}

}
