package com.example.emergencylink.Exceptions;

public class UserDoesNotExistException extends RuntimeException {
    public UserDoesNotExistException(int id) {
        super("User " + id + " does not exist");
    }
}