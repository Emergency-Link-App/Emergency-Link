package com.example.emergencylink.objects;

public class Admin extends User{
    public Admin(int id, String fName, String lName) {
        super(id, fName, lName, UserType.Admin);
    }

    public Admin(Admin admin){
        super(admin);
    }

    /**
     * Clone the current instance of user
     *
     * @return a cloned instance of the current instance
     */
    @Override
    public User cloneUser() {
        return new Admin(this);
    }

    /**
     * Inheritance method that validates users
     */
    @Override
    public void validateUser() {

    }
}
