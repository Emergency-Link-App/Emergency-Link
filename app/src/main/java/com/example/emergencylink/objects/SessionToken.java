package com.example.emergencylink.objects;

/**
 * Session token exists to be returned to validate that user credentials were authenticated. Can also
 * be passed around the application without leaking important user data like the password.
 * It is immutable.
 */
public class SessionToken {

    /** Key used to pass the user id between components, for example in an Intent. */
    public static final String KEY = "id";
    private final int userId;
    private final String userName;
    private final String firstName;
    private final String lastName;
    private final UserType userType;

    public SessionToken(int userId, String userName, String firstName, String lastName, UserType userType){
        this.userId = userId;
        this.userName = userName;
        this.firstName = firstName;
        this.lastName = lastName;
        this.userType = userType;
    }

    public int getUserId() { return userId; }
    public String getUserName() { return userName; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public UserType getUserType() { return userType; }
}