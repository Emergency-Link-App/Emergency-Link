package com.example.emergencylink.business.services;
import static org.junit.Assert.assertNotNull;

import com.example.emergencylink.Exceptions.InvalidCredentialExection;
import com.example.emergencylink.business.util.FakeHasher;
import com.example.emergencylink.persistence.fake.StubCredentialRepository;
import com.example.emergencylink.Exceptions.InvalidLoginException;
import com.example.emergencylink.persistence.fake.StubUserRepository;
import com.example.emergencylink.persistence.interfaces.CredentialRepository;
import com.example.emergencylink.persistence.interfaces.UserRepository;

import org.junit.Before;
import org.junit.Test;

public class LoginServiceTest {
    private UserRepository userRepo;
    private CredentialRepository credentialRepository;
    private LoginService loginService;


    @Before
    public void setup(){
        this.userRepo = new StubUserRepository();
        this.credentialRepository = new StubCredentialRepository();
        this.loginService = new LoginService(userRepo,credentialRepository,new FakeHasher());

    }

    @Test
    public void testAuthenticationWithValidCredsPasses(){
        assertNotNull(loginService.authenticate("test","test"));
    }

    @Test(expected = InvalidCredentialExection.class)
    public void testAuthenticationWithInvalidUserFails(){
        loginService.authenticate("timmyJo","123");
    }

    @Test(expected = InvalidCredentialExection.class)
    public void testAuthenticationWithInvalidPasswordFails(){
        loginService.authenticate("HankHill","123");
    }

    @Test(expected = InvalidLoginException.class)
    public void testAuthenticationWithNullPasswordFails(){
        loginService.authenticate("HankHill", null);
    }

    @Test(expected = InvalidLoginException.class)
    public void testAuthenticationWithNullUsernameFails(){
        loginService.authenticate(null, "HankHill");
    }

    @Test(expected = InvalidLoginException.class)
    public void testAuthenticationWithEmptyPasswordFails(){
        loginService.authenticate("HankHill", "");
    }

    @Test(expected = InvalidLoginException.class)
    public void testAuthenticationWithEmptyUsernameFails(){
        loginService.authenticate("", "HankHill");
    }
}
