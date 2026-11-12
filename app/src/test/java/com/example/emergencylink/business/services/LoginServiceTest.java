package com.example.emergencylink.business.services;
import static org.junit.Assert.assertNotNull;

import com.example.emergencylink.business.util.FakeHasher;
import com.example.emergencylink.persistence.fake.StubCredentialRepository;
import com.example.emergencylink.Exceptions.AuthenticationFailedException;
import com.example.emergencylink.persistence.fake.StubUserRepository;
import com.example.emergencylink.persistence.interfaces.CredentialRepository;
import com.example.emergencylink.persistence.interfaces.UserRepository;

import org.junit.Test;

public class LoginServiceTest {
    @Test
    public void testAuthenticationWithValidCredsPasses(){
        UserRepository userRepo = new StubUserRepository();
        CredentialRepository credentialRepository = new StubCredentialRepository();
        LoginService loginService = new LoginService(userRepo,credentialRepository,new FakeHasher());

        assertNotNull(loginService.authenticate("ThePropaneMan","LadyBird123!"));
    }

    @Test(expected = AuthenticationFailedException.class)
    public void testAuthenticationWithInvalidUserFails(){
        UserRepository userRepo = new StubUserRepository();
        CredentialRepository credentialRepository = new StubCredentialRepository();
        LoginService loginService = new LoginService(userRepo,credentialRepository,new FakeHasher());

        loginService.authenticate("timmyJo","123");
    }

    @Test(expected = AuthenticationFailedException.class)
    public void testAuthenticationWithInvalidPasswordFails(){
        UserRepository userRepo = new StubUserRepository();
        CredentialRepository credentialRepository = new StubCredentialRepository();
        LoginService loginService = new LoginService(userRepo,credentialRepository,new FakeHasher());

        loginService.authenticate("HankHill","123");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAuthenticationWithNullPasswordFails(){
        UserRepository userRepo = new StubUserRepository();
        CredentialRepository credentialRepository = new StubCredentialRepository();
        LoginService loginService = new LoginService(userRepo,credentialRepository,new FakeHasher());
        loginService.authenticate("HankHill", null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAuthenticationWithNullUsernameFails(){
        UserRepository userRepo = new StubUserRepository();
        CredentialRepository credentialRepository = new StubCredentialRepository();
        LoginService loginService = new LoginService(userRepo,credentialRepository,new FakeHasher());
        loginService.authenticate(null, "HankHill");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAuthenticationWithEmptyPasswordFails(){
        UserRepository userRepo = new StubUserRepository();
        CredentialRepository credentialRepository = new StubCredentialRepository();
        LoginService loginService = new LoginService(userRepo,credentialRepository,new FakeHasher());
        loginService.authenticate("HankHill", "");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAuthenticationWithEmptyUsernameFails(){
        UserRepository userRepo = new StubUserRepository();
        CredentialRepository credentialRepository = new StubCredentialRepository();
        LoginService loginService = new LoginService(userRepo,credentialRepository,new FakeHasher());
        loginService.authenticate("", "HankHill");
    }
}
