package com.example.emergencylink.Exceptions;

public class IncidentDoesNotExistException extends RuntimeException {
    public IncidentDoesNotExistException(int id) {
        super("\"Incident with ID: \" + id +\" does not exist\"");
    }
}
