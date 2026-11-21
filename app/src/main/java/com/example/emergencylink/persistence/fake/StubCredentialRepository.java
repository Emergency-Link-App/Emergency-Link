package com.example.emergencylink.persistence.fake;

import com.example.emergencylink.business.util.FakeHasher;
import com.example.emergencylink.objects.Credential;
import com.example.emergencylink.persistence.interfaces.CredentialRepository;
import java.util.ArrayList;

/*
This a StubCredential Repository for storing users usernames and passwords. Used for testing and development
 */
public class StubCredentialRepository implements CredentialRepository {
    private final ArrayList<Credential> credentials;

    public StubCredentialRepository(){
        this.credentials = new ArrayList<Credential>();
        setupFakeData();
    }
    @Override
    public Credential getCredentialByUserName(String userName) {
        Credential result =  credentials.stream()
                .filter(e-> e.getUserName().equals(userName))
                .findFirst().orElse(null);
        return result;
    }

    public void add(Credential credential){
        this.credentials.add(credential);
    }

    //Used to update a password. Change username needs to be handled another way.
    @Override
    public void update(Credential credential) {
        credentials.removeIf(e->e.getUserName().equals(credential.getUserName()));
        credentials.add(credential);
    }

    @Override
    public void deleteByUserName(String userName) {
        credentials.removeIf(e->e.getUserName().equals(userName));
    }

    @Override
    public void renameCredential(String oldUsername, String newUserName) {
        Credential credential = credentials.stream().filter(e->e.getUserName().equals(oldUsername))
                .findFirst().orElse(null);
        if(credential != null){

        }

    }


    private void setupFakeData(){
        credentials.add(new Credential("test", FakeHasher.FAKE_SALT+"test",FakeHasher.FAKE_SALT));
        credentials.add(new Credential("test1", FakeHasher.FAKE_SALT+"test1",FakeHasher.FAKE_SALT));
    }
}
