package com.example.emergencylink.business.services;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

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

    @Test
    public void testAuthenticationWithInvalidUserFails(){
        UserRepository userRepo = new StubUserRepository();
        LoginService loginService = new LoginService(userRepo);

        assertNull(loginService.authenticate("timmyJo","123"));
    }

    @Test
    public void testAuthenticationWithInvalidPasswordFails(){
        UserRepository userRepo = new StubUserRepository();
        LoginService loginService = new LoginService(userRepo);

        assertNull(loginService.authenticate("HankHill","123"));
    }
    @Test
    public void testAuthenticationWithNullPasswordFails(){
        UserRepository userRepo = new StubUserRepository();
        LoginService loginService = new LoginService(userRepo);
        assertNull(loginService.authenticate("HankHill", null));
    }
    @Test
    public void testAuthenticationWithNullUsernameFails(){
        UserRepository userRepo = new StubUserRepository();
        LoginService loginService = new LoginService(userRepo);
        assertNull(loginService.authenticate(null, "HankHill"));
    }
    @Test
    public void testAuthenticationWithEmptyPasswordFails(){
        UserRepository userRepo = new StubUserRepository();
        LoginService loginService = new LoginService(userRepo);
        assertNull(loginService.authenticate("HankHill", ""));
    }
    @Test
    public void testAuthenticationWithEmptyUsernameFails(){
        UserRepository userRepo = new StubUserRepository();
        LoginService loginService = new LoginService(userRepo);
        assertNull(loginService.authenticate("", "HankHill"));
    }
}
