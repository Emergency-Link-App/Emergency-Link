package com.example.emergencylink.objects;

/**
 * Abstract class represents the parent class for all user types
 */
public abstract class User {

    public static final int InvalidId = -1;     //invalid user ID

    protected int id = InvalidId;   //userID initialized to -1
    protected String fName;       //first name
    protected String lName;       // last name
    protected UserType userType;  //user type [firstResponder, admin, civilian, manager]

    public User(String fName, String lName, UserType userType){
        this.fName = fName;
        this.lName = lName;
        this.userType = userType;
    }
    //Constructor
    public User(int id, String fName, String lName){
        this.id = id;
        this.fName = fName;
        this.lName = lName;
    }

    //Constructor
    public User(int id, String fName, String lName, UserType userType){
        this(id, fName, lName);
        this.userType = userType;
    }

    //constructor
    public User(User user){
        this.id = user.id;
        this.fName = user.fName;
        this.lName = user.lName;
        this.userType = user.userType;
    }

    /**Clone the current instance of user
     * @return a cloned instance of the current instance
     */
    public abstract User cloneUser();

    /**Inheritance method that validates users
     * @throws IllegalArgumentException with invalid objects
     */
    public abstract void validateUser();

    //Getters & Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public UserType getUserType() {
        return userType;
    }

    public void setUserType(UserType userType) {
        this.userType = userType;
    }

    public String getLName() {
        return lName;
    }

    public void setLName(String lName) {
        this.lName = lName;
    }

    public String getFName() {
        return fName;
    }

    public void setFName(String fName) {
        this.fName = fName;
    }

    /**
     * format a users full name
     * @return "firstName lastName" in this format
     */
    public String getFullName(){
        return fName + " " + lName;
    }
}
