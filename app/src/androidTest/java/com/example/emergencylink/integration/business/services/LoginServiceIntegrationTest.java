package com.example.emergencylink.integration.business.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.emergencylink.Exceptions.InvalidCredentialException;
import com.example.emergencylink.Exceptions.InvalidLoginException;
import com.example.emergencylink.business.services.LoginService;
import com.example.emergencylink.business.services.UserService;

import com.example.emergencylink.business.util.PasswordHasher;
import com.example.emergencylink.business.util.RealPasswordHasher;

import com.example.emergencylink.objects.Credential;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;

import com.example.emergencylink.persistence.interfaces.CredentialRepository;
import com.example.emergencylink.persistence.real.AppDatabaseHelper;
import com.example.emergencylink.persistence.real.SQLCredentialRepository;
import com.example.emergencylink.persistence.real.SQLUserRepository;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.security.SecureRandom;
import java.util.Base64;

@RunWith(AndroidJUnit4.class)
public class LoginServiceIntegrationTest {

    private AppDatabaseHelper dbHelper;
    private UserService userService;
    private CredentialRepository credentialRepo;
    private PasswordHasher hasher;
    private LoginService loginService;
    private SQLUserRepository userRepo;
    private User bobby;
    private User peggy;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();

        dbHelper = new AppDatabaseHelper(context, null);
        userRepo = new SQLUserRepository(dbHelper);
        userService = new UserService(userRepo, new RealPasswordHasher(new SecureRandom()), new SQLCredentialRepository(dbHelper));


        credentialRepo = new SQLCredentialRepository(dbHelper);
        hasher = new RealPasswordHasher(new SecureRandom());
        loginService = new LoginService(userRepo, credentialRepo, hasher);

        bobby = userService.add(User.FromUserCreation("bhill", "Propane123!", "Bobby", "Hill",
                UserType.FirstResponder, IncidentType.FIRE));
        peggy = userService.add(User.FromUserCreation("phill", "Dispatch456!", "Peggy", "Hill",
                UserType.Dispatcher, null));

    }

    @After
    public void tearDown() {
        dbHelper.close();
    }

    // Stores a credential the way the app would: salted and hashed.
    private void addCredential(String userName, String password) {
        String salt = hasher.getNextSalt();
        credentialRepo.add(new Credential(userName, hasher.hash(password, salt), salt));
    }

    // Runs a login that must fail and returns the error message.
    private String failureMessage(String userName, String password) {
        try {
            loginService.authenticate(userName, password);
        } catch (InvalidCredentialException e) {
            return e.getMessage();
        }
        throw new AssertionError("Expected the login to be rejected");
    }

    // ---------- successful logins ----------

    @Test
    public void testValidLoginReturnsTokenWithUserDetails() {
        SessionToken token = loginService.authenticate("bhill", "Propane123!");

        assertEquals(bobby.getId(), token.getUserId());
        assertEquals("bhill", token.getUserName());
        assertEquals("Bobby", token.getFirstName());
        assertEquals("Hill", token.getLastName());
        assertEquals(UserType.FirstResponder, token.getUserType());
    }

    @Test
    public void testEachUserGetsTheirOwnToken() {
        SessionToken token = loginService.authenticate("phill", "Dispatch456!");

        assertEquals(peggy.getId(), token.getUserId());
        assertEquals("Peggy", token.getFirstName());
        assertEquals(UserType.Dispatcher, token.getUserType());
    }

    @Test
    public void testLoginUsesTheSaltStoredWithTheCredential() {
        String customSalt = Base64.getEncoder().encodeToString("OtherSalt".getBytes());

        userRepo.add(User.Dispatcher("Kahn", "Souphanousinphone", "ksouph"));
        credentialRepo.add(new Credential("ksouph",
                hasher.hash("Secret789!", customSalt), customSalt));

        SessionToken token = loginService.authenticate("ksouph", "Secret789!");

        assertEquals("ksouph", token.getUserName());
    }

    // ---------- rejected logins ----------

    @Test(expected = InvalidCredentialException.class)
    public void testWrongPasswordIsRejected() {
        loginService.authenticate("bhill", "wrong");
    }

    @Test(expected = InvalidCredentialException.class)
    public void testPasswordIsCaseSensitive() {
        loginService.authenticate("bhill", "propane123!");
    }

    @Test(expected = InvalidCredentialException.class)
    public void testUnknownUserNameIsRejected() {
        loginService.authenticate("nobody", "Propane123!");
    }

    @Test(expected = InvalidCredentialException.class)
    public void testOneUsersPasswordDoesNotWorkForAnotherUser() {
        loginService.authenticate("bhill", "Dispatch456!");
    }

    @Test
    public void testWrongPasswordAndUnknownUserGiveTheSameMessage() {
        // The message must not reveal whether the username exists.
        String wrongPassword = failureMessage("bhill", "wrong");
        String unknownUser = failureMessage("nobody", "wrong");

        assertEquals(wrongPassword, unknownUser);
    }

    // ---------- invalid input ----------

    @Test(expected = InvalidLoginException.class)
    public void testEmptyUserNameIsRejected() {
        loginService.authenticate("", "Propane123!");
    }

    @Test(expected = InvalidLoginException.class)
    public void testEmptyPasswordIsRejected() {
        loginService.authenticate("bhill", "");
    }

    // ---------- password changes ----------

    @Test
    public void testLoginSucceedsWithNewPasswordAfterChange() {
        userService.updatePassword("bhill", "NewPropane789!");

        SessionToken token = loginService.authenticate("bhill", "NewPropane789!");

        assertEquals(bobby.getId(), token.getUserId());
        assertEquals("bhill", token.getUserName());
    }

    @Test(expected = InvalidCredentialException.class)
    public void testLoginFailsWithOldPasswordAfterChange() {
        userService.updatePassword("bhill", "NewPropane789!");

        loginService.authenticate("bhill", "Propane123!");
    }

    @Test
    public void testPasswordChangeGeneratesNewSalt() {
        Credential before = credentialRepo.getCredentialByUserName("bhill");

        userService.updatePassword("bhill", "NewPropane789!");

        Credential after = credentialRepo.getCredentialByUserName("bhill");
        assertNotEquals(before.getSalt(), after.getSalt());
        assertNotEquals(before.getPassword(), after.getPassword());
    }

    @Test
    public void testChangingToSamePasswordStillLogsIn() {
        userService.updatePassword("bhill", "Propane123!");

        assertEquals("bhill", loginService.authenticate("bhill", "Propane123!").getUserName());
    }

    @Test
    public void testPasswordChangeDoesNotAffectOtherUser() {
        userService.updatePassword("bhill", "NewPropane789!");

        SessionToken token = loginService.authenticate("phill", "Dispatch456!");

        assertEquals(peggy.getId(), token.getUserId());
    }
}