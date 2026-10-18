package com.example.emergencylink.Exceptions;

/**
 * Exception class for when a searched ID is not found
 */
public class IdDoesNotExist extends RuntimeException {
    public IdDoesNotExist(String message) {
        super(message);
    }
}
