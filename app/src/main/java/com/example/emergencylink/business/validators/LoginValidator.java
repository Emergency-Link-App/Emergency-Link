package com.example.emergencylink.business.validators;

import com.example.emergencylink.Exceptions.InvalidLoginException;
import com.example.emergencylink.business.util.Strings;
import com.example.emergencylink.objects.User;

import java.util.ArrayList;
import java.util.List;

public class LoginValidator extends Validator<User>{

    public LoginValidator(){
        super(InvalidLoginException::new);
    }

    /**
     * @param user [username, password] you want to validate
     * @return list of error messages if any
     */
    @Override
    public List<String> validate(User user) {

        //stores the errors
        ArrayList<String> errors = new ArrayList<>();

        //check fields
        if (user == null) {
            errors.add("User must not be null");
        }
        else {
            if (Strings.isBlank(user.getUserName())) errors.add("Username cannot be blank");
            if (Strings.isBlank(user.getPassword())) errors.add("Password cannot be blank");
        }

        return errors;
    }
}
