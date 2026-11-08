package com.example.emergencylink.business.validators;

import com.example.emergencylink.Exceptions.InvalidUserException;
import com.example.emergencylink.business.util.Strings;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;

import java.util.ArrayList;
import java.util.List;

public class UserValidator extends Validator<User>{

    public UserValidator(){
        super(InvalidUserException::new);
    }
    @Override
    public List<String> validate(User user){
        List<String> errors = new ArrayList<>();

        if(Strings.isBlank(user.getFirstName())) errors.add("First Name is required");
        if(Strings.isBlank(user.getLastName())) errors.add("Last name is required");
        if(user.getId()<0) errors.add("User ID cannot be negative");
        if(user.getUserType()==null){
            errors.add("User type is required");
        }
        if(user.getUserType()!=null && user.getUserType() == UserType.FirstResponder){
            if(user.getCallStatus() == null){errors.add("Call Status must not be null for First Responders");}
            if(user.getIncidentType() ==null){errors.add("Incident Type must not be null for First Responders");}
        }

        return errors;
     }

}
