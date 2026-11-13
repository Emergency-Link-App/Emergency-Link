package com.example.emergencylink.Exceptions;

import java.util.List;

public class InvalidUnitException extends RuntimeException {
    public InvalidUnitException(List<String> errors){
        super(String.join(", ", errors));
    }
    public InvalidUnitException(String message){
        super(message);
    }
}
