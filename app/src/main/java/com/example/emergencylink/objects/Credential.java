package com.example.emergencylink.objects;

/**
 * This class represents a set of credentials and user passwords. The password is stored as a
 * hash along with the salt that was used to produce it.
 */
public class Credential {
    private String userName;
    private String password;
    private String salt;

    public Credential(String userName, String password, String salt){
        this.userName = userName;
        this.password = password;
        this.salt = salt;
    }

    public String getUserName(){
        return this.userName;
    }
    public String getPassword(){
        return this.password;
    }
    public String getSalt(){
        return this.salt;
    }

    public void setUserName(String userName){this.userName = userName;}
}