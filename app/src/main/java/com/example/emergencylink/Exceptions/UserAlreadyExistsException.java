package com.example.emergencylink.Exceptions;

public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException(String userName) {
        super("The username " + userName + " is already taken");
    }
}
