package com.example.emergencylink.Exceptions;

public class InvalidIdException extends RuntimeException {
    public InvalidIdException() {
        super("Incident ID must be greater than 0");
    }

    public InvalidIdException(String msg) {
        super(msg);
    }
}
