package com.example.emergencylink.persistence.interfaces;

import com.example.emergencylink.objects.Credential;

/**
 * Simple repository used to retrieve a set of credentials based on userId.
 */
public interface CredentialRepository {
    public Credential getCredentialByUserName(String userName);
    public void add(Credential credential);
}
