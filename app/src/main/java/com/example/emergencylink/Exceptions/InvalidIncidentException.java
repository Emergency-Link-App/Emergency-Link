package com.example.emergencylink.Exceptions;
import java.util.List;
public class InvalidIncidentException extends ValidationException {
    public InvalidIncidentException(List<String>errors){super(errors);}
}
