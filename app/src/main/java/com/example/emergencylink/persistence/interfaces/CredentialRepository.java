package com.example.emergencylink.persistence.interfaces;

import com.example.emergencylink.objects.Credential;

/**
 * Defines operations for retrieving and managing user credentials.
 */
public interface CredentialRepository {

    /**
     * Retrieves credentials associated with a username.
     *
     * @param userName the username to search for
     * @return the matching credential, or null if not found
     */
    public Credential getCredentialByUserName(String userName);

    /**
     * Adds a credential.
     *
     * @param credential the credential to add
     */
    public void add(Credential credential);

    /**
     * Updates an existing credential.
     *
     * @param credential the updated credential
     */
    public void update(Credential credential);

    /**
     * Deletes credentials associated with a username.
     *
     * @param userName the username to delete
     */
    public void deleteByUserName(String userName);

    /**
     * Changes the username associated with a credential.
     *
     * @param oldUsername the current username
     * @param newUserName the new username
     */
    public void renameCredential(String oldUsername, String newUserName);
}