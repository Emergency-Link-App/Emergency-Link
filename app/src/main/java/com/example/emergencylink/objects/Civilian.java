package com.example.emergencylink.objects;

public class Civilian extends User{
    public Civilian(int id, String fName, String lName) {
        super(id, fName, lName, UserType.Civilian);
    }

    /**
     * Inheritance method that validates users
     */
    @Override
    public void validateUser() {

    }
}
