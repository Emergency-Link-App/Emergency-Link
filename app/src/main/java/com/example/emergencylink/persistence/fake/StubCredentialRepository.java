package com.example.emergencylink.persistence.fake;

import com.example.emergencylink.business.util.FakeHasher;
import com.example.emergencylink.objects.Credential;
import com.example.emergencylink.persistence.interfaces.CredentialRepository;
import java.util.ArrayList;

/**
 * Stub implementation of the CredentialRepository interface.
 * Stores usernames and passwords in memory using an ArrayList.
 * Provides fake credentials for testing and development.
 */
public class StubCredentialRepository implements CredentialRepository {

    // Stores the credentials currently available in the repository.
    private final ArrayList<Credential> credentials;

    /**
     * Initializes the credential list and populates it with fake data.
     */
    public StubCredentialRepository(){
        this.credentials = new ArrayList<Credential>();
        setupFakeData();
    }

    /**
     * Finds and returns the credential associated with a username.
     *
     * @param userName the username to search for
     * @return the matching Credential, or null if no match is found
     */
    @Override
    public Credential getCredentialByUserName(String userName) {
        Credential result =  credentials.stream()
                .filter(e-> e.getUserName().equals(userName))
                .findFirst().orElse(null);
        return result;
    }

    /**
     * Adds a new credential to the repository.
     *
     * @param credential the credential to add
     */
    public void add(Credential credential){
        this.credentials.add(credential);
    }

    /**
     * Replaces the existing credential associated with the same username.
     *
     * @param credential the updated credential
     */
    @Override
    public void update(Credential credential) {
        credentials.removeIf(e->e.getUserName().equals(credential.getUserName()));
        credentials.add(credential);
    }

    /**
     * Removes all credentials associated with the specified username.
     *
     * @param userName the username whose credentials should be deleted
     */
    @Override
    public void deleteByUserName(String userName) {
        credentials.removeIf(e->e.getUserName().equals(userName));
    }

    /**
     * Finds a credential using its old username.
     * Currently, this method does not perform the rename operation.
     *
     * @param oldUsername the existing username
     * @param newUserName the intended new username
     */
    @Override
    public void renameCredential(String oldUsername, String newUserName) {
        Credential credential = credentials.stream().filter(e->e.getUserName().equals(oldUsername))
                .findFirst().orElse(null);
        if(credential != null){

        }

    }


    /**
     * Adds predefined fake credentials for testing and development.
     */
    private void setupFakeData(){
        credentials.add(new Credential("test", FakeHasher.FAKE_SALT+"test",FakeHasher.FAKE_SALT));
        credentials.add(new Credential("test1", FakeHasher.FAKE_SALT+"test1",FakeHasher.FAKE_SALT));
    }
}