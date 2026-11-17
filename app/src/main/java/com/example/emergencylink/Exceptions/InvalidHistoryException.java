package com.example.emergencylink.Exceptions;

import java.util.List;

public class InvalidHistoryException extends ValidationException {
    public InvalidHistoryException(List<String> errors){super(errors);}
}
