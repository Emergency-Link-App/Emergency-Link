package com.example.emergencylink.Exceptions;

import java.util.List;

public class InvalidAddressException extends ValidationException{
    public InvalidAddressException(List<String> errors){super(errors);}
}
