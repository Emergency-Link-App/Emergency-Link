package com.example.emergencylink.business.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.security.SecureRandom;

public class PasswordHasherTest {
    private static final String PASSWORD = "Comp3350@umanitoba123!";
    @Test
    public void verify_CorrectPasswordReturnsTrue(){
        RealPasswordHasher passwordHasher = new RealPasswordHasher(new SecureRandom());
        String salt = passwordHasher.getNextSalt();
        String hash = passwordHasher.hash(PASSWORD,salt);
        assertTrue(passwordHasher.verify(PASSWORD, salt, hash));
    }

    @Test
    public void verifyWrongPassword(){
        RealPasswordHasher passwordHasher = new RealPasswordHasher(new SecureRandom());
        String salt = passwordHasher.getNextSalt();
        String hash = passwordHasher.hash(PASSWORD, salt);
        assertFalse(passwordHasher.verify("123",salt,hash));
    }
    @Test
    public void verifyIsCaseSensitive(){
        RealPasswordHasher passwordHasher = new RealPasswordHasher(new SecureRandom());
        String salt = passwordHasher.getNextSalt();
        String hash = passwordHasher.hash(PASSWORD, salt);
        assertFalse(passwordHasher.verify("comp3350@umanitoba123!",salt,hash));
    }
    @Test
    public void verifyWrongSaltReturnsFalse(){
        RealPasswordHasher passwordHasher = new RealPasswordHasher(new SecureRandom());
        String salt = passwordHasher.getNextSalt();
        String hash = passwordHasher.hash(PASSWORD, salt);
        String salt2 = passwordHasher.getNextSalt();
        assertFalse(passwordHasher.verify(PASSWORD,salt2,hash));
    }
    @Test
    public void hashReturnsSameStringWithMatchingSaltAndPassword(){
        RealPasswordHasher passwordHasher = new RealPasswordHasher(new SecureRandom());
        String salt = passwordHasher.getNextSalt();
        String hash1 = passwordHasher.hash(PASSWORD, salt);
        String hash2 = passwordHasher.hash(PASSWORD, salt);
        assertEquals(hash1,hash2);
    }

    @Test
    public void hashReturnsDifferentHashwithDifferentSalt(){
        RealPasswordHasher passwordHasher = new RealPasswordHasher(new SecureRandom());
        String salt1 = passwordHasher.getNextSalt();
        String salt2 = passwordHasher.getNextSalt();
        String hash1 = passwordHasher.hash(PASSWORD, salt1);
        String hash2 = passwordHasher.hash(PASSWORD, salt2);
        assertNotEquals(hash1,hash2);
    }

    @Test
    public void generatedSaltIsDifferentEachTime(){
        RealPasswordHasher passwordHasher = new RealPasswordHasher(new SecureRandom());
        assertNotEquals(passwordHasher.getNextSalt(), passwordHasher.getNextSalt());
    }
}
