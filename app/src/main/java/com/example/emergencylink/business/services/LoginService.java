package com.example.emergencylink.business.services;

import com.example.emergencylink.Exceptions.AuthenticationFailedException;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.persistence.interfaces.UserRepository;
import com.example.emergencylink.persistence.query.UserQuery;
import java.util.List;

/**
 * Login service exists to authenticate user credentials and return a session token for application state
 */
public class LoginService {
    private final UserRepository userRepo;
    public LoginService(UserRepository userRepo){
        this.userRepo = userRepo;
    }

    /**
     * Authenticates a set of username and passwords. Returns a SessionToken if the credentials were
     * validated. Returns null if the credentials could not be validated.
     * @param username to check
     * @param password to check
     * @return SessionToken for valid usernames and password
     * @throws IllegalArgumentException for empty username or password
     * @throws AuthenticationFailedException for all other non-successful queries
     */
    public SessionToken authenticate(String username, String password) throws IllegalArgumentException, AuthenticationFailedException {

        String authFailMsg = "The Username or Password you entered is Incorrect";

        //validate empty and null inputs
        if( isBlank(username) || isBlank(password)){
            String msg = "%s is Invalid. Please try again...";
            String cause = isBlank(username) ? "Username" : "Password";

            throw new IllegalArgumentException(String.format(msg, cause));

        }

        // no user found
        UserQuery query = UserQuery.builder().userName(username.trim()).limit(1).build();
        List<User> users = userRepo.find(query);
        if(users.isEmpty()){
            throw new AuthenticationFailedException(authFailMsg);
        }
        User user = users.get(0);

        //if username and password are correct return a token
        //otherwise throw exception
        if(user.getPassword().equals(password)){
            return new SessionToken(user.getId(),user.getUserName(),user.getFirstName(), user.getLastName(),
                    user.getUserType());
        }else{
            throw new AuthenticationFailedException(authFailMsg);
        }
    }

    private boolean isBlank(String s){
        return s==null || s.isBlank();
    }
}
