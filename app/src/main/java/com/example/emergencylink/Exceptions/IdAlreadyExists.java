package com.example.emergencylink.Exceptions;

public class IdAlreadyExists extends RuntimeException {
    public IdAlreadyExists(String message) {
        super(message);
    }
}
