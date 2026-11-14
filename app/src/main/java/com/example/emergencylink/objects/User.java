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
    private String userName;
    private String password;

    private User(int id,String firstName, String lastName, String userName, UserType userType, CallStatus status, IncidentType incidentType){
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.userName = userName;
        this.userType = userType;
        if(userType == UserType.FirstResponder){
            this.responderDetails = new ResponderDetails(incidentType,status);
        }

    }


    /**Clone the current instance of user
     * @return a cloned instance of the current instance
     */
    @Override
    public User clone(){
        CallStatus status = null;
        IncidentType type = null;
        if(responderDetails!=null){
            status = responderDetails.getStatus();
            type = responderDetails.getType();
        }
        return new User(this.id, this.firstName, this.lastName, this.userName,this.userType, status, type);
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

    public String getPassword(){return this.password;}
    public String getUserName(){return this.userName;}

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String fName) {
        this.firstName = fName;
    }

    public void setUserName(String username){
        this.userName = username;
    }

    public CallStatus getCallStatus() {
        return responderDetails == null ? null : responderDetails.getStatus();
    }

    public IncidentType getIncidentType(){
        return responderDetails == null ? null : responderDetails.getType();
    }

    public void setStatus(CallStatus status){
        this.responderDetails.setStatus(status);
    }
    public void setIncidentType(IncidentType type){this.responderDetails.setType(type);}

    public void setPassword(String password) { this.password = password;}

    /**
     * format a users full name
     * @return "firstName lastName" in this format
     */
    public String getFullName(){
        return firstName + " " + lastName;
    }

    public static User FromRecord(int id, String firstName, String lastName, String userName, UserType userType,
                                  CallStatus status, IncidentType type){
        return new User(id, firstName, lastName,userName, userType, status, type);

    }

    public static User FromLogin(String userName, String password){

        User tempUser = new User(0, null, null, userName,null, null ,null );

        tempUser.setUserName(userName);
        tempUser.setPassword(password);

        return tempUser;
    }

    public static User FirstResponder(String first, String last, String userName,
                                      CallStatus status, IncidentType type) {
        return new User(0, first, last, userName, UserType.FirstResponder, status, type);
    }

    public static User FirstResponder(String first, String last,
                                      CallStatus status, IncidentType type) {
        return FirstResponder(first, last, null, status, type);
    }
    public static User Dispatcher(String firstName, String lastName, String userName){
        return new User(0, firstName, lastName, userName,UserType.Dispatcher, null, null);
    }
}
