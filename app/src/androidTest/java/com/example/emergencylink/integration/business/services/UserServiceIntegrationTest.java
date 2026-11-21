package com.example.emergencylink.integration.business.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.content.Context;
import android.database.Cursor;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.emergencylink.Exceptions.InvalidUserException;
import com.example.emergencylink.Exceptions.UserDoesNotExistException;
import com.example.emergencylink.business.services.UserService;

import com.example.emergencylink.business.util.RealPasswordHasher;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.Credential;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;

import com.example.emergencylink.persistence.interfaces.CredentialRepository;
import com.example.emergencylink.persistence.real.AppDatabaseHelper;
import com.example.emergencylink.persistence.real.DbContract;
import com.example.emergencylink.persistence.real.SQLCredentialRepository;
import com.example.emergencylink.persistence.real.SQLUserRepository;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

@RunWith(AndroidJUnit4.class)
public class UserServiceIntegrationTest {

    private AppDatabaseHelper dbHelper;
    private UserService userService;
    private CredentialRepository credsRepo;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        dbHelper = new AppDatabaseHelper(context, null);
        this.credsRepo = new SQLCredentialRepository(dbHelper);
        userService = new UserService(
                new SQLUserRepository(dbHelper),
                new RealPasswordHasher(new SecureRandom()),credsRepo);

        userService.add(User.FirstResponder("Bobby", "Hill", "bhill", CallStatus.Available, IncidentType.FIRE));
        userService.add(User.FirstResponder("Pan", "Rogers", "progers", CallStatus.Available, IncidentType.POLICE));
        userService.add(User.FirstResponder("Lilly", "Smith", "lsmith", CallStatus.Available, IncidentType.EMT));
        userService.add(User.FirstResponder("Philip", "Fry", "pfry", CallStatus.Responding, IncidentType.EMT));
        userService.add(User.FirstResponder("Hank", "Hill", "hhill", CallStatus.Responding, IncidentType.EMT));
        userService.add(User.Dispatcher("Peggy", "Hill", "phill"));
    }

    @After
    public void tearDown() {
        dbHelper.close();
    }

    // Collecting first names, sorted, so assertions don't depend on row order.
    private ArrayList<String> firstNames(ArrayList<User> users) {
        ArrayList<String> names = new ArrayList<>();
        for (User user : users) {
            names.add(user.getFirstName());
        }
        Collections.sort(names);
        return names;
    }

    // Loads a seeded user by first name, so tests don't depend on row ids.
    private User getByFirstName(String firstName) {
        for (User user : userService.getAll()) {
            if (user.getFirstName().equals(firstName)) {
                return user;
            }
        }
        throw new AssertionError("No user named " + firstName);
    }

    @Test
    public void testNoFiltersReturnsEveryone() {
        ArrayList<User> result = (ArrayList<User>) userService.findUsers(null,null,null);

        assertEquals(6, result.size());
    }

    @Test
    public void testFilterByUserTypeFirstResponder() {
        ArrayList<User> result = (ArrayList<User>) userService.findUsers(UserType.FirstResponder, null, null);

        assertEquals(Arrays.asList("Bobby", "Hank", "Lilly", "Pan", "Philip"), firstNames(result));
    }

    @Test
    public void testFilterByUserTypeDispatcher() {
        ArrayList<User> result = (ArrayList<User>) userService.findUsers(UserType.Dispatcher, null, null);

        assertEquals(Arrays.asList("Peggy"), firstNames((ArrayList<User>) result));
    }

    @Test
    public void testFilterByStatusExcludesDispatcher() {
        ArrayList<User> result = (ArrayList<User>) userService.findUsers(null, CallStatus.Available, null);

        assertEquals(Arrays.asList("Bobby", "Lilly", "Pan"), firstNames((ArrayList<User>) result));
    }

    @Test
    public void testFilterByIncidentType() {
        ArrayList<User> result = (ArrayList<User>) userService.findUsers(null, null, IncidentType.EMT);

        assertEquals(Arrays.asList("Hank", "Lilly", "Philip"), firstNames((ArrayList<User>) result));
    }

    @Test
    public void testCombinedStatusAndIncidentType() {
        ArrayList<User> result = (ArrayList<User>) userService.findUsers(null, CallStatus.Responding, IncidentType.EMT);

        assertEquals(Arrays.asList("Hank", "Philip"), firstNames((ArrayList<User>) result));
    }

    @Test
    public void testAllThreeFiltersTogether() {
        ArrayList<User> result = (ArrayList<User>) userService.findUsers(
                UserType.FirstResponder, CallStatus.Available, IncidentType.EMT);

        assertEquals(Arrays.asList("Lilly"), firstNames((ArrayList<User>) result));
    }

    @Test
    public void testFiltersWithNoMatchReturnEmptyList() {
        // Nobody is a Fire responder who is also Responding.
        ArrayList<User> result = (ArrayList<User>) userService.findUsers(null, CallStatus.Responding, IncidentType.FIRE);

        assertTrue(result.isEmpty());
    }

    @Test
    public void testDispatcherWithStatusReturnsEmptyListInsteadOfThrowing() {
        // UserQuery would throw for this combination, so findUsers has to guard against it.
        ArrayList<User> result = (ArrayList<User>) userService.findUsers(UserType.Dispatcher, CallStatus.Available, null);

        assertTrue(result.isEmpty());
    }

    @Test
    public void testAddedFirstResponderIsSavedWithAllFields() {
        User added = userService.add(User.FirstResponder(
                "Dale", "Gribble", "dgribble", CallStatus.Unavailable, IncidentType.POLICE));

        assertTrue(added.getId() > 0);

        User loaded = userService.getById(added.getId());
        assertEquals("Dale", loaded.getFirstName());
        assertEquals("Gribble", loaded.getLastName());
        assertEquals("dgribble", loaded.getUserName());
        assertEquals(UserType.FirstResponder, loaded.getUserType());
        assertEquals(CallStatus.Unavailable, loaded.getCallStatus());
        assertEquals(IncidentType.POLICE, loaded.getIncidentType());
    }

    @Test
    public void testAddedDispatcherHasNoResponderDetails() {
        User added = userService.add(User.Dispatcher("Kahn", "Souphanousinphone", "ksouph"));

        User loaded = userService.getById(added.getId());
        assertEquals(UserType.Dispatcher, loaded.getUserType());
        assertNull(loaded.getCallStatus());
        assertNull(loaded.getIncidentType());
    }

    @Test
    public void testGetByIdReturnsNullForUnknownUser() {
        assertNull(userService.getById(9999));
    }

    @Test
    public void testUpdatingStatusIsSaved() {
        User bobby = getByFirstName("Bobby");
        bobby.setStatus(CallStatus.Responding);

        userService.updateUser(bobby);

        assertEquals(CallStatus.Responding, userService.getById(bobby.getId()).getCallStatus());
    }

    @Test
    public void testUpdatingIncidentTypeIsSaved() {
        User bobby = getByFirstName("Bobby");
        bobby.setIncidentType(IncidentType.POLICE);

        userService.updateUser(bobby);

        assertEquals(IncidentType.POLICE, userService.getById(bobby.getId()).getIncidentType());
    }

    @Test
    public void testUpdatingNameIsSaved() {
        User bobby = getByFirstName("Bobby");
        bobby.setLastName("Hill-Smith");

        userService.updateUser(bobby);

        User loaded = userService.getById(bobby.getId());
        assertEquals("Hill-Smith", loaded.getLastName());
        // The responder details must be untouched by a name change.
        assertEquals(CallStatus.Available, loaded.getCallStatus());
        assertEquals(IncidentType.FIRE, loaded.getIncidentType());
    }

    @Test
    public void testUpdatedStatusShowsUpInFilters() {
        User bobby = getByFirstName("Bobby");
        bobby.setStatus(CallStatus.Responding);
        userService.updateUser(bobby);

        ArrayList<String> responding = firstNames((ArrayList<User>) userService.findUsers(null, CallStatus.Responding, null));
        ArrayList<String> available = firstNames((ArrayList<User>) userService.findUsers(null, CallStatus.Available, null));

        assertTrue(responding.contains("Bobby"));
        assertTrue(!available.contains("Bobby"));
    }

    @Test
    public void testUpdatingOneUserDoesNotChangeOthers() {
        User bobby = getByFirstName("Bobby");
        bobby.setStatus(CallStatus.Unavailable);

        userService.updateUser(bobby);

        assertEquals(CallStatus.Available, getByFirstName("Pan").getCallStatus());
        assertEquals(CallStatus.Responding, getByFirstName("Hank").getCallStatus());
    }

    @Test
    public void testUpdatingDispatcherKeepsNoResponderDetails() {
        User peggy = getByFirstName("Peggy");
        peggy.setLastName("Hill-Smith");

        userService.updateUser(peggy);

        User loaded = userService.getById(peggy.getId());
        assertEquals("Hill-Smith", loaded.getLastName());
        assertEquals(UserType.Dispatcher, loaded.getUserType());
        assertNull(loaded.getCallStatus());
    }

    @Test(expected = UserDoesNotExistException.class)
    public void testUpdatingUnknownUserThrows() {
        User ghost = User.FromRecord(9999, "Ghost", "User", "ghost", "pass1",
                UserType.FirstResponder, CallStatus.Available, IncidentType.FIRE);

        userService.updateUser(ghost);
    }

    @Test
    public void testUpdatingUnknownUserDoesNotCreateIt() {
        User ghost = User.FromRecord(9999, "Ghost", "User", "ghost", "pass2",
                UserType.FirstResponder, CallStatus.Available, IncidentType.FIRE);

        try {
            userService.updateUser(ghost);
            fail("Expected the unknown user to be rejected");
        } catch (UserDoesNotExistException expected) {
            // rejected
        }

        assertNull(userService.getById(9999));
        assertEquals(6, userService.getAll().size());
    }

    @Test(expected = InvalidUserException.class)
    public void testAddFirstResponderWithoutStatusIsRejected() {
        userService.add(User.FirstResponder("No", "Status", "nostatus", null, IncidentType.FIRE));
    }

    @Test(expected = InvalidUserException.class)
    public void testAddFirstResponderWithoutIncidentTypeIsRejected() {
        userService.add(User.FirstResponder("No", "Type", "notype", CallStatus.Available, null));
    }

    @Test(expected = InvalidUserException.class)
    public void testAddUserWithBlankFirstNameIsRejected() {
        userService.add(User.Dispatcher("", "Hill", "blankfirst"));
    }

    @Test(expected = InvalidUserException.class)
    public void testAddUserWithBlankLastNameIsRejected() {
        userService.add(User.Dispatcher("Peggy", "", "blanklast"));
    }

    @Test
    public void testRejectedUserIsNotSaved() {
        try {
            userService.add(User.FirstResponder("No", "Status", "nostatus", null, IncidentType.FIRE));
        } catch (InvalidUserException expected) {
            // validation fails before anything is written
        }

        assertEquals(6, userService.getAll().size());
    }

    @Test(expected = InvalidUserException.class)
    public void testUpdateToInvalidStateIsRejected() {
        User bobby = getByFirstName("Bobby");
        bobby.setStatus(null);

        userService.updateUser(bobby);
    }

    @Test
    public void testRejectedUpdateLeavesStoredUserUnchanged() {
        User bobby = getByFirstName("Bobby");
        bobby.setStatus(null);

        try {
            userService.updateUser(bobby);
        } catch (InvalidUserException expected) {
            // the stored row must not have been touched
        }

        assertEquals(CallStatus.Available, userService.getById(bobby.getId()).getCallStatus());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddUserThatAlreadyHasAnIdIsRejected() {
        userService.add(getByFirstName("Bobby"));   // already has an id from the database
    }

    @Test(expected = InvalidUserException.class)
    public void testAddUserWithoutUserNameIsRejected() {
        userService.add(User.Dispatcher("No", "Username", null));
    }

    @Test(expected = InvalidUserException.class)
    public void testAddUserWithBlankUserNameIsRejected() {
        userService.add(User.Dispatcher("No", "Username", "   "));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetByIdWithInvalidIdThrows() {
        userService.getById(User.InvalidId);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetByIdWithNegativeIdThrows() {
        userService.getById(-5);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddingNullUserThrows() {
        userService.add(null);
    }

    @Test(expected = UserDoesNotExistException.class)
    public void testUpdatingUserThatWasNeverSavedThrows() {
        // A valid user with no id yet (id 0), so updateUser must not treat it as an existing row.
        userService.updateUser(User.Dispatcher("New", "Person", "newperson"));
    }

    @Test
    public void testDispatcherWithIncidentTypeReturnsEmptyList() {
        ArrayList<User> result = (ArrayList<User>) userService.findUsers(UserType.Dispatcher, null, IncidentType.FIRE);

        assertTrue(result.isEmpty());
    }
    @Test
    public void testUserNameChangeReplacesStoredCredential(){
        Credential before = credsRepo.getCredentialByUserName("phill");
        User peggy = userService.findUsers(UserType.Dispatcher, null, null).get(0);
        peggy.setUserName("peggyHill");

        userService.updateUser(peggy);

        Credential after = credsRepo.getCredentialByUserName("peggyHill");
        assertNotNull(after);
        assertEquals(before.getPassword(), after.getPassword());
        assertEquals(before.getSalt(), after.getSalt());
        assertNull(credsRepo.getCredentialByUserName("phill"));
    }

    // ---------- password changes ----------

    // Counts the credential rows stored for a user name, so duplicates would be caught.
    private int credentialRowCount(String userName) {
        try (Cursor cursor = dbHelper.getReadableDatabase().query(
                "SELECT COUNT(*) FROM " + DbContract.Credentials.TABLE
                        + " WHERE " + DbContract.Credentials.USER_NAME + " = ?",
                new String[]{userName})) {
            cursor.moveToFirst();
            return cursor.getInt(0);
        }
    }

    @Test
    public void testUpdatePasswordReplacesStoredCredentialRow() {
        Credential before = credsRepo.getCredentialByUserName("bhill");

        userService.updatePassword("bhill", "BrandNew123!");

        Credential after = credsRepo.getCredentialByUserName("bhill");
        assertNotNull(after);
        assertEquals(1, credentialRowCount("bhill"));
        assertNotEquals(before.getPassword(), after.getPassword());
        assertNotEquals(before.getSalt(), after.getSalt());
        assertTrue(new RealPasswordHasher(new SecureRandom())
                .verify("BrandNew123!", after.getSalt(), after.getPassword()));
    }

    @Test
    public void testUpdatePasswordDoesNotChangeOtherUsersCredential() {
        Credential before = credsRepo.getCredentialByUserName("progers");

        userService.updatePassword("bhill", "BrandNew123!");

        Credential after = credsRepo.getCredentialByUserName("progers");
        assertEquals(before.getPassword(), after.getPassword());
        assertEquals(before.getSalt(), after.getSalt());
    }

    @Test
    public void testUpdatePasswordForUnknownUserThrowsAndStoresNothing() {
        try {
            userService.updatePassword("nobody", "BrandNew123!");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            assertNull(credsRepo.getCredentialByUserName("nobody"));
        }
    }

    @Test
    public void testUpdatePasswordWithBlankInputThrows() {
        String[][] badInputs = {{null, "pw"}, {"", "pw"}, {"bhill", null}, {"bhill", ""}, {"bhill", "   "}};
        Credential before = credsRepo.getCredentialByUserName("bhill");

        for (String[] input : badInputs) {
            try {
                userService.updatePassword(input[0], input[1]);
                fail("Expected IllegalArgumentException for " + Arrays.toString(input));
            } catch (IllegalArgumentException expected) {
                // expected
            }
        }

        Credential after = credsRepo.getCredentialByUserName("bhill");
        assertEquals(before.getPassword(), after.getPassword());
    }

}
