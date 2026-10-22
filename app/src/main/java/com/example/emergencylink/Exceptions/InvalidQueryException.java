package com.example.emergencylink.Exceptions;

import java.util.List;

public class InvalidQueryException extends RuntimeException {
    public InvalidQueryException(List<String> errors){
        super(String.join(", ", errors));
    }
}
