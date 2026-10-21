package com.example.emergencylink.objects;

public class Dispatcher extends User{

    private CallStatus status;

    public Dispatcher(int id, String fName, String lName) {
        super(id, fName, lName, UserType.Dispatcher);
        this.status = CallStatus.Unavailable;
    }

    public Dispatcher(Dispatcher user) {
        super(user);
        this.status = user.getStatus();
    }

    /**
     * Clone the current instance of user
     *
     * @return a cloned instance of the current instance
     */
    @Override
    public User cloneUser() {
        return new Dispatcher(this);
    }

    /**
     * Inheritance method that validates users
     *
     * @throws IllegalArgumentException with invalid objects
     */
    @Override
    public void validateUser() {
        if(this.status == null) throw new IllegalArgumentException("Dispatcher status cannot be null");
    }

    //Getters and Setters
    public CallStatus getStatus() {
        return status;
    }

    public void setStatus(CallStatus status) {
        this.status = status;
    }
}
