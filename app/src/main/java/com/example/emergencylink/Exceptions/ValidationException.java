package com.example.emergencylink.Exceptions;

import java.util.ArrayList;
import java.util.List;

public abstract class ValidationException extends RuntimeException{
    private final List<String> errors;
    protected ValidationException(List<String> errors){
        super(String.join(";", errors));
        this.errors = new ArrayList<>(errors);
    }

    public List<String> getErrors(){return errors;}

}
