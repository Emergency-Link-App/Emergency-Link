package com.example.emergencylink.objects;

/**
 * Represents a user of the application, either a dispatcher or a first responder. First responders
 * also carry responder details (their incident type and call status); other user types do not.
 * Instances are created through the static factory methods.
 */
public class User {

    /** Id used for a user that has no valid id. */
    public static final int InvalidId = -1;
    /** Id given to a user that has not been saved yet. */
    public static final int NEW_ID = 0;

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



    /**
     * format a users full name
     * @return "firstName lastName" in this format
     */
    public String getFullName(){
        return firstName + " " + lastName;
    }

    /**
     * Rebuilds a user from stored data, keeping the id it was saved with.
     *
     * @param id the stored user id
     * @param firstName first name
     * @param lastName last name
     * @param userName login user name
     * @param password the stored password value
     * @param userType the type of user
     * @param status call status, only used for first responders
     * @param type incident type, only used for first responders
     * @return the rebuilt user
     */
    public static User FromRecord(int id, String firstName, String lastName,String userName, String password,
                                  UserType userType, CallStatus status, IncidentType type){
        return new User(id, firstName, lastName,userName, password, userType, status, type);

    }

    /**
     * Creates a user that only holds login details, used when a person is signing in.
     * Every other field is left empty.
     *
     * @param userName the user name entered
     * @param password the password entered
     * @return a new user with no id, name or type
     */
    public static User FromLogin(String userName, String password){

        return new User(User.NEW_ID, null, null, userName,password, null ,null, null );
    }

    /**
     * Creates a new, unsaved user from the account creation form. A first responder starts
     * out with the Available call status.
     *
     * @param username login user name
     * @param password the password chosen
     * @param fname first name
     * @param lname last name
     * @param userType the type of user to create
     * @param incidentType incident type, only used for first responders
     * @return a new user without an id
     */
    public static User FromUserCreation(String username, String password, String fname, String lname, UserType userType, IncidentType incidentType){
        return new User(User.NEW_ID, fname, lname, username, password, userType, CallStatus.Available, incidentType);
    }

    /**
     * Creates a new first responder with an empty user name and password.
     *
     * @param firstName first name
     * @param lastName last name
     * @param status the responder's call status
     * @param type the type of incident the responder handles
     * @return a new first responder without an id
     */
    public static User FirstResponder(String firstName, String lastName, CallStatus status, IncidentType type){
        return new User(User.NEW_ID, firstName, lastName, "","",UserType.FirstResponder, status, type);
    }

    /**
     * Creates a new first responder with a user name and a default test password.
     *
     * @param firstName first name
     * @param lastName last name
     * @param userName login user name
     * @param status the responder's call status
     * @param type the type of incident the responder handles
     * @return a new first responder without an id
     */
    public static User FirstResponder(String firstName, String lastName, String userName,
                                      CallStatus status, IncidentType type){
        return new User(User.NEW_ID, firstName, lastName, userName, "testPassword1", UserType.FirstResponder, status, type);
    }

    /**
     * Creates a new dispatcher with a default test password. Dispatchers have no responder details.
     *
     * @param firstName first name
     * @param lastName last name
     * @param userName login user name
     * @return a new dispatcher without an id
     */
    public static User Dispatcher(String firstName, String lastName, String userName){
        return new User(User.NEW_ID, firstName, lastName, userName,"testPassword1",UserType.Dispatcher, null, null);
    }
}