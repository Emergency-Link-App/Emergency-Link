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
    private LoginService confirmService;
    private final SessionToken bob =
            new SessionToken(1, "bob", "Bob", "Smith", UserType.Dispatcher);

    private UserRepository mockUserRepository;
    private CredentialRepository mockCredentialRepository;
    private FakeHasher mockHasher;
    private LoginService mockLoginService;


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

        StubCredentialRepository creds = new StubCredentialRepository();
        creds.add(new Credential("bob", FakeHasher.FAKE_SALT + "secret", FakeHasher.FAKE_SALT));
        confirmService = new LoginService(new StubUserRepository(), creds, new FakeHasher());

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
        assertTrue(confirmService.confirmPassword(bob, "secret"));
    }

    @Test
    public void testConfirmPasswordWrongReturnsFalse() {
        assertFalse(confirmService.confirmPassword(bob, "nope"));
    }

    @Test
    public void testConfirmPasswordEmptyOrNullReturnsFalse() {
        assertFalse(confirmService.confirmPassword(bob, ""));
        assertFalse(confirmService.confirmPassword(bob, null));
    }

    @Test
    public void testConfirmPasswordUnknownUserReturnsFalse() {
        SessionToken ghost = new SessionToken(9, "ghost", "G", "H", UserType.Dispatcher);
        assertFalse(confirmService.confirmPassword(ghost, "secret"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConfirmPasswordNullTokenThrows() {
        confirmService.confirmPassword(null, "secret");
    }
    @Test
    public void testConfirmPasswordEmptyNeverTouchesRepository() {
        assertFalse(mockLoginService.confirmPassword(bob, ""));
        verifyNoInteractions(mockCredentialRepository);
    }
}
