package com.example.emergencylink.business.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import java.util.Random;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
/**
 * This is the real password hasher use this for everything if possible.
 * It hashes passwords with PBKDF2 (HMAC-SHA256) and a per-user random salt. Salts and hashes are
 * both handled as Base64 strings.
 */
public class RealPasswordHasher implements PasswordHasher{
    private final Random random;
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 1000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_BYTES = 16;


    public RealPasswordHasher(Random random){
        this.random = random;
    }

    /**
     * Generates a new random salt.
     *
     * @return a Base64 string of random bytes
     */
    public String getNextSalt(){
        byte[] salt = new byte[SALT_BYTES];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    /**
     * Hashes a password with the given salt. The same password and salt always give the same hash.
     * The password characters are cleared from memory once the hash is made.
     *
     * @param password the password to hash
     * @param salt a Base64 salt, normally from {@link #getNextSalt()}
     * @return the Base64 encoded hash
     * @throws IllegalStateException if the hashing algorithm is not available
     * @throws IllegalArgumentException if the salt is not valid Base64
     */
    public  String hash(String password, String salt){
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(),
                Base64.getDecoder().decode(salt), ITERATIONS, KEY_LENGTH);
        try{
            byte[] hash = SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        }catch(NoSuchAlgorithmException | InvalidKeySpecException e){
            throw new IllegalStateException("Password hashing failed",e);
        }finally{
            spec.clearPassword();
        }
    }

    /**
     * Checks a password against a stored hash. The comparison takes the same time whether or not
     * the bytes match, so it does not leak information through timing.
     *
     * @param password the password to check
     * @param salt the Base64 salt that was stored with the hash
     * @param expectedHash the stored Base64 hash
     * @return true if the password produces the expected hash
     */
    public boolean verify(String password, String salt, String expectedHash){
        byte[] actual = Base64.getDecoder().decode(hash(password,salt));
        byte[] expected = Base64.getDecoder().decode(expectedHash);
        return MessageDigest.isEqual(actual,expected);
    }
}