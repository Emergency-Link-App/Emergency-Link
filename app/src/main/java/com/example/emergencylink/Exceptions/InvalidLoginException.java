package com.example.emergencylink.Exceptions;

import java.util.List;

public class InvalidLoginException extends ValidationException {
    public InvalidLoginException(List<String> errors) {
        super(errors);
    }
}
