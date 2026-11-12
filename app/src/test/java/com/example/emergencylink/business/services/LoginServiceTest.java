package com.example.emergencylink.business.services;
import static org.junit.Assert.assertNotNull;

import com.example.emergencylink.Exceptions.AuthenticationFailedException;
import com.example.emergencylink.persistence.fake.StubUserRepository;
import com.example.emergencylink.persistence.interfaces.UserRepository;

import org.junit.Test;

public class LoginServiceTest {
    @Test
    public void testAuthenticationWithValidCredsPasses(){
        UserRepository userRepo = new StubUserRepository();
        LoginService loginService = new LoginService(userRepo);

        assertNotNull(loginService.authenticate("ThePropaneMan","LadyBird123!"));
    }

    @Test(expected = AuthenticationFailedException.class)
    public void testAuthenticationWithInvalidUserFails(){
        UserRepository userRepo = new StubUserRepository();
        LoginService loginService = new LoginService(userRepo);

        loginService.authenticate("timmyJo","123");
    }

    @Test(expected = AuthenticationFailedException.class)
    public void testAuthenticationWithInvalidPasswordFails(){
        UserRepository userRepo = new StubUserRepository();
        LoginService loginService = new LoginService(userRepo);

        loginService.authenticate("HankHill","123");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAuthenticationWithNullPasswordFails(){
        UserRepository userRepo = new StubUserRepository();
        LoginService loginService = new LoginService(userRepo);
        loginService.authenticate("HankHill", null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAuthenticationWithNullUsernameFails(){
        UserRepository userRepo = new StubUserRepository();
        LoginService loginService = new LoginService(userRepo);
        loginService.authenticate(null, "HankHill");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAuthenticationWithEmptyPasswordFails(){
        UserRepository userRepo = new StubUserRepository();
        LoginService loginService = new LoginService(userRepo);
        loginService.authenticate("HankHill", "");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAuthenticationWithEmptyUsernameFails(){
        UserRepository userRepo = new StubUserRepository();
        LoginService loginService = new LoginService(userRepo);
        loginService.authenticate("", "HankHill");
    }
}
