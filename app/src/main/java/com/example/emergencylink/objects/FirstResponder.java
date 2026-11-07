package com.example.emergencylink.objects;

import android.telecom.Call;

/**
 * Class representing the First responder user type.
 * A subclass of the user class.
 * These users have a type  as well as a current status
 *<p>type - first responder type (EMT, Fire or Police)
 *<p>status - current status (available, responding, unavailable)
 */
public class FirstResponder extends User{

    private IncidentType type;      //[fire, police, emt]
    private CallStatus status;    //current status

    //Constructor
    public FirstResponder(String fName, String lName, IncidentType type){
        super(fName, lName, UserType.FirstResponder);
        this.status = CallStatus.Available;
        this.type = type;
    }

    public FirstResponder(String username, String password){
        super(UserType.FirstResponder, username, password);
        this.status = CallStatus.Available;
    }
    public FirstResponder(int id, String fName, String lName) {
        super(id, fName, lName, UserType.FirstResponder);
        this.status = CallStatus.Available;
    }

    //Constructor
    public FirstResponder(int id, String fName, String lName, IncidentType type) {
        super(id, fName, lName, UserType.FirstResponder);
        this.type = type;
        this.status = CallStatus.Available;
    }

    public FirstResponder(FirstResponder user) {
        super(user);
        this.type = user.getType();
        this.status = user.getStatus();
    }

    /**
     * Clone the current instance of user
     *
     * @return a cloned instance of the current instance
     */
    @Override
    public User cloneUser() {
        return new FirstResponder(this);
    }

    /**
     * subclass validation.
     * Specifically validates attr of first responder that are unique to it
     * @throws IllegalArgumentException with invalid objects
     */
    @Override
    public void validateUser(){
        if(type == null) throw new IllegalArgumentException("First responder type cannot be null");
        if(status == null) throw new IllegalArgumentException("First responder status cannot be null");
    };

    //Getters & Setters
    public IncidentType getType() {
        return type;
    }

    public void setType(IncidentType type) {
        this.type = type;
    }

    public CallStatus getStatus() {
        return status;
    }

    public void setStatus(CallStatus status) {
        this.status = status;
    }
}
