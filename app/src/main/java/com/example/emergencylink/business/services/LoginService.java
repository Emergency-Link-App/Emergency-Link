package com.example.emergencylink.business.services;

import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.persistence.interfaces.UserRepository;
import com.example.emergencylink.persistence.query.UserQuery;
import java.util.List;

/**
 * Login service exists to authenticate user credentials and return a session token for application state
 */
public class LoginService {
    private UserRepository userRepo;
    public LoginService(UserRepository userRepo){
        this.userRepo = userRepo;
    }

    /**
     * Authenticates a set of username and passwords. Returns a SessionToken if the credentials were
     * validated. Returns null if the credentials could not be validated.
     * @param username
     * @param password
     * @return
     */
    public SessionToken authenticate(String username, String password){
        if( isBlank(username) || isBlank(password)){
            return null;
        }
        UserQuery query = UserQuery.builder().userName(username.trim()).build();
        List<User> users = userRepo.find(query);
        int listSize = users.size();
        if(listSize>1){
            throw new IllegalStateException("Duplicate usernames found in user repository.");
        }else if(listSize==0){
            return null;
        }
        User user = users.get(0);
        /*
         * we only return null, we don't identify what caused the authentication to fail to avoid
         * leaking user details
         */
        if(user.getPassword().equals(password)){
            return new SessionToken(user.getId(),user.getUserName(),user.getFName(), user.getLName(),
                    user.getUserType());
        }else{
            return null;
        }
    }

    private boolean isBlank(String s){
        return s==null || s.isBlank();
    }
}
