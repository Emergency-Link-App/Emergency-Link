package com.example.emergencylink.business;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import com.example.emergencylink.business.services.LoginService;
import com.example.emergencylink.persistence.fake.StubUserRepository;
import com.example.emergencylink.persistence.interfaces.UserRepository;
import org.junit.Assert.*;
import org.junit.Test;

public class LoginServiceTest {
    @Test
    public void testAuthenticationWithValidCreds(){
        UserRepository userRepo = new StubUserRepository();
        LoginService loginService = new LoginService(userRepo);

        assertNotNull(loginService.authenticate("HankHill","Ladybird123!"));
    }

    @Test
    public void testAuthenticationWithInvalidUser(){
        UserRepository userRepo = new StubUserRepository();
        LoginService loginService = new LoginService(userRepo);

        assertNull(loginService.authenticate("timmyJo","123"));
    }

    @Test
    public void testAuthenticationWithInvalidPassword(){
        UserRepository userRepo = new StubUserRepository();
        LoginService loginService = new LoginService(userRepo);

        assertNull(loginService.authenticate("HankHill","123"));
    }
}
