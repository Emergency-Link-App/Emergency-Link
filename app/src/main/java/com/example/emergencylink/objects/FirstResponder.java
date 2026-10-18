package com.example.emergencylink.objects;

public class FirstResponder extends User{
    public FirstResponder(int id, String fName, String lName) {
        super(id, fName, lName, UserType.FirstResponder);
    }
}
