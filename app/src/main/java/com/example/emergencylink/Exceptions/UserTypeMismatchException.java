package com.example.emergencylink.Exceptions;

public class UserTypeMismatchException extends RuntimeException {
    public UserTypeMismatchException() {
        super("The selected user is not of correct type.");
    }
}

