package com.example.emergencylink.objects;

import java.io.Serializable;

/**
 * Session token exists to be returned to validate that user credentials were authenticated. Can also
 * be passed around the application without leaking important user data like the password.
 */
public class SessionToken implements Serializable {

    // for passing session token between pages
    public static final String KEY = "session_token";

    int userId;
    String userName;
    String firstName;
    String lastName;
    UserType userType;

    public SessionToken(int userId, String userName, String firstName, String lastName, UserType userType){
        this.userId = userId;
        this.userName = userName;
        this.firstName = firstName;
        this.lastName = lastName;
        this.userType = userType;
    }
}
