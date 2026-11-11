package com.example.emergencylink.business.util;

/**
 * This is a fake password hasher used for testing. This provides a deterministic way of testing passwords.
 * Not meants to be used in production.
 */
public class FakeHasher implements PasswordHasher{
    public static final String FAKE_SALT = "SoySauce";

    public String getNextSalt(){
        return FAKE_SALT;
    }

    public String hash(String password, String salt){
        return salt+password;
    }
    public boolean verify(String password, String salt, String expectedHash){
        return (salt+password).equals(expectedHash);
    }
}
