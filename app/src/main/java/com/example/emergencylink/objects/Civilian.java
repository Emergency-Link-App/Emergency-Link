package com.example.emergencylink.objects;

public class Civilian extends User{
    public Civilian(int id, String fName, String lName) {
        super(id, fName, lName, UserType.Civilian);
    }

    public Civilian(Civilian user) {
        super(user);
    }

    /**
     * Clone the current instance of user
     *
     * @return a cloned instance of the current instance
     */
    @Override
    public User cloneUser() {
        return new Civilian(this);
    }

    /**
     * Inheritance method that validates users
     */
    @Override
    public void validateUser() {

    }
}
