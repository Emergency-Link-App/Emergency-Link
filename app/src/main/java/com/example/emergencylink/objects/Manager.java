package com.example.emergencylink.objects;

public class Manager extends User{
    public Manager(int id, String fName, String lName) {
        super(id, fName, lName, UserType.Manager);
    }

    public Manager(Manager user) {
        super(user);
    }

    /**
     * Clone the current instance of user
     *
     * @return a cloned instance of the current instance
     */
    @Override
    public User cloneUser() {
        return new Manager(this);
    }

    /**
     * Inheritance method that validates users
     */
    @Override
    public void validateUser() {

    }
}
