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
    public String getNextSalt(){
        byte[] salt = new byte[SALT_BYTES];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }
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

    public boolean verify(String password, String salt, String expectedHash){
        byte[] actual = Base64.getDecoder().decode(hash(password,salt));
        byte[] expected = Base64.getDecoder().decode(expectedHash);
        return MessageDigest.isEqual(actual,expected);
    }
}
