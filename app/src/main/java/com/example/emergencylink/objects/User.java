package com.example.emergencylink.objects;

/**
 * Abstract class represents the parent class for all user types
 */
public class User {

    public static final int InvalidId = -1;     //invalid user ID

    private int id = InvalidId;   //userID initialized to -1
    private String firstName;       //first name
    private String lastName;       // last name
    private UserType userType;  //user type [firstResponder, admin, civilian, manager]
    private ResponderDetails responderDetails;

    private User(int id,String firstName, String lastName, UserType userType, CallStatus status, IncidentType incidentType){
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.userType = userType;
        if(userType == UserType.FirstResponder){
            this.responderDetails = new ResponderDetails(incidentType,status);
        }
    }


    /**Clone the current instance of user
     * @return a cloned instance of the current instance
     */
    public User clone(){
        CallStatus status = null;
        IncidentType type = null;
        if(responderDetails!=null){
            status = responderDetails.getStatus();
            type = responderDetails.getType();
        }
        return new User(this.id, this.firstName, this.lastName,this.userType, status, type);
    }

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
        if(userType == UserType.FirstResponder && responderDetails == null){
            responderDetails = new ResponderDetails(null,null);
        }else if(userType != UserType.FirstResponder){
            responderDetails = null;
        }
    }
    public String getUserName(){return this.userName;}
    public String getPassword(){return this.password;}

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFName(String fName) {
        this.firstName = firstName;
    }

    public CallStatus getCallStatus(){
        if(this.userType == UserType.FirstResponder){
            return responderDetails.getStatus();
        }else{
            throw new IllegalStateException("Call Status not a valid attribute for this user type.");
        }
    }
    public IncidentType getIncidentType(){
        if(this.userType.equals(UserType.FirstResponder)){
            return responderDetails.getType();
        }else{
            throw new IllegalStateException("Incident Type not a valid attribute for user type " +
                    this.getUserType() +".");
        }
    }
    public void setStatus(CallStatus status){
        if(this.userType != UserType.FirstResponder){
            throw new IllegalStateException("User type " + this.getUserType() + "does not have a status");
        }
        if(this.responderDetails ==null){
            throw new IllegalStateException("ResponderDetails cannot be null for first responder");
        }
        this.responderDetails.setSetatus(status);
    }

    /**
     * format a users full name
     * @return "firstName lastName" in this format
     */
    public String getFullName(){
        return firstName + " " + lastName;
    }

    public static User FromRecord(int id, String firstName, String lastName, UserType userType,
                                  CallStatus status, IncidentType type){
        return new User(id, firstName, lastName, userType, status, type);

    }
    public static User FirstResponder(String firstName, String lastName, CallStatus status, IncidentType type){
        return new User(0, firstName, lastName, UserType.FirstResponder, status, type);
    }


}
