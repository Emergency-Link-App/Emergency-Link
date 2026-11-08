package com.example.emergencylink.business.validators;

import com.example.emergencylink.Exceptions.ValidationException;

import java.util.List;
import java.util.function.Function;

public abstract class Validator <T>{
    private final Function<List<String>, ? extends ValidationException> exceptionFactory;
    protected Validator(Function<List<String>, ? extends ValidationException> exceptionFactory){
        this.exceptionFactory = exceptionFactory;
    }
    public final void validateOrThrow(T target){
        List<String> errors = validate(target);
        if(!errors.isEmpty()) throw exceptionFactory.apply(errors);
    }

    public abstract List<String> validate(T target);
}
