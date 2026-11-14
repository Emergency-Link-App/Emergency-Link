package com.example.emergencylink.business.validators;

import com.example.emergencylink.Exceptions.InvalidUserException;
import com.example.emergencylink.business.util.Strings;
import com.example.emergencylink.objects.User;

import java.util.ArrayList;
import java.util.List;

public class UserCreationValidator extends Validator<User> {

    public UserCreationValidator(){
        super(InvalidUserException::new);
    }

    @Override
    public List<String> validate(User target) {
        ArrayList<String> errors = new ArrayList<>();
        if(target == null){
            throw new IllegalArgumentException("User must not be null");
        }
        if(Strings.isBlank(target.getUserName())) errors.add("Username cannot be blank");
        if(Strings.isBlank(target.getPassword())) errors.add("Password cannot be blank");
        if(Strings.isBlank(target.getFirstName())) errors.add("FirstName cannot be blank");
        if(Strings.isBlank(target.getLastName())) errors.add("LastName cannot be blank");
        if(target.getUserType() == null) errors.add("UserType cannot be blank");


        return errors;
    }
}
