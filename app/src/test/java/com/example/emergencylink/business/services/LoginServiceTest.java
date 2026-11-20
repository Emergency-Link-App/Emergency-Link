package com.example.emergencylink.business.services;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import com.example.emergencylink.Exceptions.InvalidCredentialExection;
import com.example.emergencylink.business.util.FakeHasher;
import com.example.emergencylink.objects.Credential;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.objects.UserType;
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

    private UserRepository mockUserRepository;
    private CredentialRepository mockCredentialRepository;
    private FakeHasher mockHasher;
    private LoginService mockLoginService;
    private final SessionToken testUser =
            new SessionToken(1, "test", "Test", "User", UserType.Dispatcher);


    @Before
    public void setup(){
        this.userRepo = new StubUserRepository();
        this.credentialRepository = new StubCredentialRepository();
        this.loginService = new LoginService(userRepo,credentialRepository,new FakeHasher());

        //setup mock as well
        this.mockUserRepository = mock(UserRepository.class);
        this.mockCredentialRepository = mock(CredentialRepository.class);
        this.mockHasher = mock(FakeHasher.class);
        this.mockLoginService = new LoginService(mockUserRepository,mockCredentialRepository,mockHasher);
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
        mockLoginService.authenticate("HankHill", null);
    }

    @Test(expected = InvalidLoginException.class)
    public void testAuthenticationWithNullUsernameFails(){
        mockLoginService.authenticate(null, "HankHill");
    }

    @Test(expected = InvalidLoginException.class)
    public void testAuthenticationWithEmptyPasswordFails(){
        mockLoginService.authenticate("HankHill", "");
    }

    @Test(expected = InvalidLoginException.class)
    public void testAuthenticationWithEmptyUsernameFails(){
        mockLoginService.authenticate("", "HankHill");
    }

    @Test
    public void testConfirmPasswordCorrectReturnsTrue() {
        assertTrue(loginService.confirmPassword(testUser, "test"));
    }

    @Test
    public void testConfirmPasswordWrongReturnsFalse() {
        assertFalse(loginService.confirmPassword(testUser, "nope"));
    }

    @Test
    public void testConfirmPasswordEmptyOrNullReturnsFalse() {
        assertFalse(loginService.confirmPassword(testUser, ""));
        assertFalse(loginService.confirmPassword(testUser, null));
    }

    @Test
    public void testConfirmPasswordUnknownUserReturnsFalse() {
        SessionToken ghost = new SessionToken(9, "ghost", "G", "H", UserType.Dispatcher);
        assertFalse(loginService.confirmPassword(ghost, "test"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConfirmPasswordNullTokenThrows() {
        loginService.confirmPassword(null, "test");
    }
}
