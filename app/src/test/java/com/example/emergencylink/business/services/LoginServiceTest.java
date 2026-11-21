package com.example.emergencylink.business.services;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import com.example.emergencylink.Exceptions.InvalidCredentialException;
import com.example.emergencylink.business.util.FakeHasher;
import com.example.emergencylink.objects.Credential;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.persistence.fake.StubCredentialRepository;
import com.example.emergencylink.Exceptions.InvalidLoginException;
import com.example.emergencylink.persistence.fake.StubUserRepository;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.persistence.interfaces.CredentialRepository;
import com.example.emergencylink.persistence.interfaces.UserRepository;

import org.junit.Before;
import org.junit.Test;

public class LoginServiceTest {
    private UserRepository userRepo;
    private CredentialRepository credentialRepository;
    private LoginService loginService;

    private UserRepository mockUserRepository;
    private CredentialRepository mockCredentialRepository;
    private FakeHasher mockHasher;
    private LoginService mockLoginService;

    @Before
    public void setup() {
        this.userRepo = new StubUserRepository();
        this.credentialRepository = new StubCredentialRepository();
        this.loginService = new LoginService(userRepo, credentialRepository, new FakeHasher());

        //setup mock as well
        this.mockUserRepository = mock(UserRepository.class);
        this.mockCredentialRepository = mock(CredentialRepository.class);
        this.mockHasher = mock(FakeHasher.class);
        this.mockLoginService = new LoginService(mockUserRepository, mockCredentialRepository, mockHasher);
    }

    @Test
    public void testAuthenticationWithValidCredsPasses() {
        assertNotNull(loginService.authenticate("test", "test"));
    }

    @Test(expected = InvalidCredentialException.class)
    public void testAuthenticationWithInvalidUserFails() {
        loginService.authenticate("timmyJo", "123");
    }

    @Test(expected = InvalidCredentialException.class)
    public void testAuthenticationWithInvalidPasswordFails() {
        loginService.authenticate("HankHill", "123");
    }

    @Test(expected = InvalidLoginException.class)
    public void testAuthenticationWithNullPasswordFails() {
        mockLoginService.authenticate("HankHill", null);
    }

    @Test(expected = InvalidLoginException.class)
    public void testAuthenticationWithNullUsernameFails() {
        mockLoginService.authenticate(null, "HankHill");
    }

    @Test(expected = InvalidLoginException.class)
    public void testAuthenticationWithEmptyPasswordFails() {
        mockLoginService.authenticate("HankHill", "");
    }

    @Test(expected = InvalidLoginException.class)
    public void testAuthenticationWithEmptyUsernameFails() {
        mockLoginService.authenticate("", "HankHill");
    }

    // ---------- password change ----------

    private UserService userServiceSharingCredentials() {
        return new UserService(userRepo, new FakeHasher(), credentialRepository);
    }

    @Test
    public void testLoginSucceedsWithNewPasswordAfterChange() {
        userServiceSharingCredentials().updatePassword("test", "newPass");

        SessionToken token = loginService.authenticate("test", "newPass");
        assertNotNull(token);
        assertEquals("test", token.getUserName());
    }

    @Test(expected = InvalidCredentialException.class)
    public void testLoginFailsWithOldPasswordAfterChange() {
        userServiceSharingCredentials().updatePassword("test", "newPass");

        loginService.authenticate("test", "test");
    }

    @Test
    public void testPasswordChangeDoesNotAffectOtherUsersLogin() {
        userServiceSharingCredentials().updatePassword("test", "newPass");

        assertNotNull(loginService.authenticate("test1", "test1"));
    }

    @Test
    public void testRejectedPasswordChangeKeepsOldLogin() {
        try {
            userServiceSharingCredentials().updatePassword("test", "  ");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            assertNotNull(loginService.authenticate("test", "test"));
        }
    }
}
