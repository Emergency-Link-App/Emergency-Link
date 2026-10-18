package com.example.emergencylink.objects;

public class Admin extends User{
    public Admin(int id, String fName, String lName) {
        super(id, fName, lName, UserType.Admin);
    }

    /**
     * Inheritance method that validates users
     */
    @Override
    public void validateUser() {

    }
}
