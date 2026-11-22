package com.example.emergencylink.business.util;

/**
 * This is a fake password hasher used for testing. This provides a deterministic way of testing passwords.
 * Not meants to be used in production.
 */
public class FakeHasher implements PasswordHasher{
    /** The salt returned every time, so hashes are predictable in tests. */
    public static final String FAKE_SALT = "SoySauce";

    /**
     * Returns the same fixed salt every time.
     *
     * @return {@link #FAKE_SALT}
     */
    public String getNextSalt(){
        return FAKE_SALT;
    }

    /**
     * "Hashes" a password by putting the salt in front of it. This is not secure.
     *
     * @param password the password to hash
     * @param salt the salt to prepend
     * @return the salt followed by the password
     */
    public String hash(String password, String salt){
        return salt+password;
    }

    /**
     * Checks a password by comparing it to an expected value built the same way as {@link #hash}.
     *
     * @param password the password to check
     * @param salt the salt that was used
     * @param expectedHash the stored value to compare against
     * @return true if the salt and password together equal the expected hash
     */
    public boolean verify(String password, String salt, String expectedHash){
        return (salt+password).equals(expectedHash);
    }
}