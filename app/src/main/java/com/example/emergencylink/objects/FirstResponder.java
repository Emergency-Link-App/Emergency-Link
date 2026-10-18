package com.example.emergencylink.objects;

/**
 * Class representing the First responder user type.
 * A subclass of the user class.
 * These users have a type  as well as a current status
 *<p>type - first responder type (EMT, Fire or Police)
 *<p>status - current status (available, responding, unavailable)
 */
public class FirstResponder extends User{

    private IncidentType type;      //[fire, police, emt]
    private FirstResponderStatus status;    //current status

    //Constructor
    public FirstResponder(int id, String fName, String lName) {
        super(id, fName, lName, UserType.FirstResponder);
        this.status = FirstResponderStatus.Unavailable;
    }

    //Constructor
    public FirstResponder(int id, String fName, String lName, IncidentType type) {
        super(id, fName, lName, UserType.FirstResponder);
        this.type = type;
        this.status = FirstResponderStatus.Unavailable;
    }

    //Getters & Setters
    public IncidentType getType() {
        return type;
    }

    public void setType(IncidentType type) {
        this.type = type;
    }

    public FirstResponderStatus getStatus() {
        return status;
    }

    public void setStatus(FirstResponderStatus status) {
        this.status = status;
    }
}
