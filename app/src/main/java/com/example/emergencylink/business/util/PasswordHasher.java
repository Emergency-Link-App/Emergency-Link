package com.example.emergencylink.business.util;

/**
 * Password hasher interface
 */
public interface PasswordHasher {
    public String getNextSalt();
    public String hash(String password, String salt);
    public boolean verify(String password, String salt, String expectedHash);
}
