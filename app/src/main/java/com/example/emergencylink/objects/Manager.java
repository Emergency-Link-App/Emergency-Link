package com.example.emergencylink.objects;

public class Manager extends User{
    public Manager(int id, String fName, String lName) {
        super(id, fName, lName, UserType.Manager);
    }

    /**
     * Inheritance method that validates users
     */
    @Override
    public void validateUser() {

    }
}
