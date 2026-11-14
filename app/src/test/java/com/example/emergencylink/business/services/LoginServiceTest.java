package com.example.emergencylink.business.services;
import static org.junit.Assert.assertNotNull;

import com.example.emergencylink.Exceptions.InvalidCredentialExection;
import com.example.emergencylink.business.util.FakeHasher;
import com.example.emergencylink.persistence.fake.StubCredentialRepository;
import com.example.emergencylink.Exceptions.InvalidLoginException;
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

    @Test(expected = InvalidCredentialExection.class)
    public void testAuthenticationWithInvalidUserFails(){
        UserRepository userRepo = new StubUserRepository();
        CredentialRepository credentialRepository = new StubCredentialRepository();
        LoginService loginService = new LoginService(userRepo,credentialRepository,new FakeHasher());

        loginService.authenticate("timmyJo","123");
    }

    @Test(expected = InvalidCredentialExection.class)
    public void testAuthenticationWithInvalidPasswordFails(){
        UserRepository userRepo = new StubUserRepository();
        CredentialRepository credentialRepository = new StubCredentialRepository();
        LoginService loginService = new LoginService(userRepo,credentialRepository,new FakeHasher());

        loginService.authenticate("HankHill","123");
    }

    @Test(expected = InvalidLoginException.class)
    public void testAuthenticationWithNullPasswordFails(){
        UserRepository userRepo = new StubUserRepository();
        CredentialRepository credentialRepository = new StubCredentialRepository();
        LoginService loginService = new LoginService(userRepo,credentialRepository,new FakeHasher());
        loginService.authenticate("HankHill", null);
    }

    @Test(expected = InvalidLoginException.class)
    public void testAuthenticationWithNullUsernameFails(){
        UserRepository userRepo = new StubUserRepository();
        CredentialRepository credentialRepository = new StubCredentialRepository();
        LoginService loginService = new LoginService(userRepo,credentialRepository,new FakeHasher());
        loginService.authenticate(null, "HankHill");
    }

    @Test(expected = InvalidLoginException.class)
    public void testAuthenticationWithEmptyPasswordFails(){
        UserRepository userRepo = new StubUserRepository();
        CredentialRepository credentialRepository = new StubCredentialRepository();
        LoginService loginService = new LoginService(userRepo,credentialRepository,new FakeHasher());
        loginService.authenticate("HankHill", "");
    }

    @Test(expected = InvalidLoginException.class)
    public void testAuthenticationWithEmptyUsernameFails(){
        UserRepository userRepo = new StubUserRepository();
        CredentialRepository credentialRepository = new StubCredentialRepository();
        LoginService loginService = new LoginService(userRepo,credentialRepository,new FakeHasher());
        loginService.authenticate("", "HankHill");
    }
}
