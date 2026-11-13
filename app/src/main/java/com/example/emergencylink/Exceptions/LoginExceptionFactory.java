package com.example.emergencylink.Exceptions;

import java.util.List;

public class LoginExceptionFactory extends ValidationException {
    public LoginExceptionFactory(List<String> errors) {
        super(errors);
    }
}
