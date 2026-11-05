package com.example.emergencylink.Exceptions;
import java.util.List;
public class InvalidIncidentException extends RuntimeException{
    public InvalidIncidentException(List<String> errors){
        super(String.join(", ", errors));
    }
    public InvalidIncidentException(String message){
        super(message);
    }
}
