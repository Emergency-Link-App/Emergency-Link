package com.example.emergencylink.Exceptions;

import java.util.List;

public class InvalidUserException extends ValidationException {
    public InvalidUserException(List<String> errors){super(errors);}
}
