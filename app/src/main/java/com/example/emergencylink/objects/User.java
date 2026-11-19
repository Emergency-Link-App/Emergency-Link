package com.example.emergencylink.objects;

/**
 * Abstract class represents the parent class for all user types
 */
public class User {

    public static final int InvalidId = -1;     //invalid user ID
    public static final int NEW_ID = 0;     //invalid user ID

    private int id = InvalidId;   //userID initialized to -1
    private String firstName;       //first name
    private String lastName;       // last name
    private UserType userType;  //user type [firstResponder, admin, civilian, manager]
    private ResponderDetails responderDetails;
    private String userName;
    private String password;

    private User(int id,String firstName, String lastName, String userName, String password,UserType userType, CallStatus status, IncidentType incidentType){
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.userName = userName;
        this.userType = userType;
        this.password = password;
        if(userType == UserType.FirstResponder){
            this.responderDetails = new ResponderDetails(incidentType,status);
        }

    }


    //TODO what are we overiding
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
        return new User(this.id, this.firstName, this.lastName, this.userName,this.password,this.userType, status, type);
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

    public static User FromRecord(int id, String firstName, String lastName,String userName, String password, UserType userType,
                                  CallStatus status, IncidentType type){
        return new User(id, firstName, lastName,userName, password, userType, status, type);

    }

    public static User FromLogin(String userName, String password){

        return new User(User.NEW_ID, null, null, userName,password, null ,null, null );
    }

    public static User FromUserCreation(String username, String password, String fname, String lname, UserType userType, IncidentType incidentType){
        return new User(User.NEW_ID, fname, lname, username, password, userType, CallStatus.Available, incidentType);
    }

    //TODO fix the username
    public static User FirstResponder(String firstName, String lastName, CallStatus status, IncidentType type){
        return new User(User.NEW_ID, firstName, lastName, "","",UserType.FirstResponder, status, type);
    }
    //Just for tests
    public static User FirstResponder(String firstName, String lastName, String userName,
                                      CallStatus status, IncidentType type){
        return new User(User.NEW_ID, firstName, lastName, userName, "", UserType.FirstResponder, status, type);
    }

    //TODO make sure the same problem above isnt here
    public static User Dispatcher(String firstName, String lastName, String userName){
        return new User(User.NEW_ID, firstName, lastName, userName,"",UserType.Dispatcher, null, null);
    }
}
