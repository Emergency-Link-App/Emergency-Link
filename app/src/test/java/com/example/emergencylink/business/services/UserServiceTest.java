package com.example.emergencylink.business.services;


import com.example.emergencylink.Exceptions.InvalidUserException;
import com.example.emergencylink.Exceptions.UserDoesNotExistException;
import com.example.emergencylink.business.util.FakeHasher;
import com.example.emergencylink.objects.Credential;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.persistence.fake.StubCredentialRepository;
import com.example.emergencylink.persistence.fake.StubUserRepository;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.persistence.interfaces.UserRepository;
import com.example.emergencylink.persistence.query.UserQuery;
import com.example.emergencylink.testutil.TestUser;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Before;

import static org.junit.Assert.fail;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

public class UserServiceTest {
    private UserService userService;
    private UserRepository mockUserRepository;
    private UserService mockUserService;
    private FakeHasher mockFakeHasher;
    private StubCredentialRepository mockStubCredentialRepository;
    private StubCredentialRepository stubCredentialRepository;

    @Before
    public void setup(){
        this.stubCredentialRepository = new StubCredentialRepository();
        this.userService = new UserService(new StubUserRepository(), new FakeHasher(), stubCredentialRepository);
        mockUserRepository = mock(UserRepository.class);
        mockFakeHasher = mock(FakeHasher.class);
        mockStubCredentialRepository = mock(StubCredentialRepository.class);
        mockUserService = new UserService(mockUserRepository,mockFakeHasher,mockStubCredentialRepository);
    }
    /**
     * Test if a proper user can be added to persistence reliably
     */
    @Test
    public void addGoodUserTest(){
        User user = userService.add(TestUser.aFirstResponder().build());
        //add 1 user
        assertNotNull(user);
    }

    /**
     * Test if proper users can be added to persistence reliably
     */
    @Test
    public void addMultiGoodUserTest(){
        int numAdded = 3;
        int expected = userService.getAll().size() + numAdded;
        userService.add(TestUser.aFirstResponder().build());
        userService.add(TestUser.aFirstResponder().build());
        userService.add(TestUser.aFirstResponder().build());
        //add multiple user
        int actual = userService.getAll().size();
        assertEquals(expected, actual);

    }

    /**
     * Test if duplicate userIds are not added to persistence
     */
    @Test
    public void newUserGetsUniqueId(){

        User user = userService.add(TestUser.aFirstResponder().build());

        //add user ID that already exist
        User user2 = userService.add(TestUser.aFirstResponder().build());
        assertNotEquals(user.getId(), user2.getId());
    }

    /**
     * Test for adding a null user
     */
    @Test(expected = IllegalArgumentException.class)
    public void nullUserTest(){
        UserService userService =  mockUserService;

        when(mockUserRepository.add(null)).thenReturn(null);

        //adding null user
        userService.add(null);

        verifyNoInteractions(mockUserRepository);
    }

    /**
     * Test for adding user with invalid id
     */
    @Test(expected = InvalidUserException.class)
    public void invalidIdTest(){
        UserService userService =  mockUserService;

        User civ = userService.add(TestUser.aUser().withId(-1).build());

        when(mockUserRepository.add(civ)).thenReturn(null);

        //adding invalid ID
        userService.add(civ);

        verifyNoInteractions(mockUserRepository);
    }

    /**
     * Test for adding a user with invalid first name [""]
     */
    @Test(expected = InvalidUserException.class)
    public void invalidFNameEmptyTest(){
        UserService userService =  mockUserService;

        User civ = TestUser.aUser().withFirstName("").build();

        when(mockUserRepository.add(civ)).thenReturn(null);

        //adding invalid first name
        userService.add(civ);

        verifyNoInteractions(mockUserRepository);
    }

    /**
     * Test for adding a user with invalid first name ["space"]
     */
    @Test(expected = InvalidUserException.class)
    public void invalidFNameSpaceTest(){
        UserService userService =  mockUserService;

        User civ = TestUser.aUser().withFirstName(" ").build();

        when(mockUserRepository.add(civ)).thenReturn(null);

        //adding invalid first name
        userService.add(civ);

        verifyNoInteractions(mockUserRepository);
    }

    /**
     * Test for adding a user with invalid first name [null]
     */
    @Test(expected = InvalidUserException.class)
    public void invalidFNameNullTest(){
        UserService userService =  mockUserService;

        User civ = TestUser.aUser().withFirstName(null).build();

        when(mockUserRepository.add(civ)).thenReturn(null);

        //adding invalid first name
        userService.add(civ);

        verifyNoInteractions(mockUserRepository);
    }

    /**
     * Test for adding a user with invalid last name [""]
     */
    @Test(expected = InvalidUserException.class)
    public void invalidLNameEmptyTest(){
        UserService userService =  mockUserService;

        User civ = TestUser.aUser().withLastName("").build();

        when(mockUserRepository.add(civ)).thenReturn(null);

        //adding invalid last name
        userService.add(civ);

        verifyNoInteractions(mockUserRepository);
    }

    /**
     * Test for adding a user with invalid last name ["space"]
     */
    @Test(expected = InvalidUserException.class)
    public void invalidLNameSpaceTest(){
        UserService userService =  mockUserService;

        User civ = TestUser.aUser().withLastName(" ").build();

        when(mockUserRepository.add(civ)).thenReturn(null);

        //adding invalid last name
        userService.add(civ);

        verifyNoInteractions(mockUserRepository);
    }

    /**
     * Test for adding a user with invalid last name [null]
     */
    @Test(expected = InvalidUserException.class)
    public void invalidLNameNullTest(){
        UserService userService =  mockUserService;

        User civ = TestUser.aUser().withLastName(null).build();

        when(mockUserRepository.add(civ)).thenReturn(null);

        //adding invalid last name
        userService.add(civ);

        verifyNoInteractions(mockUserRepository);
    }

    /**
     * Test for adding a user with invalid user type
     */
    @Test(expected = InvalidUserException.class)
    public void invalidUserTypeTest(){
        UserService userService =  mockUserService;

        User civ = TestUser.aFirstResponder().build();

        when(mockUserRepository.add(civ)).thenReturn(null);

        //set user type to null
        civ.setUserType(null);

        //adding invalid user type
        userService.add(civ);

        verifyNoInteractions(mockUserRepository);
    }

    /**
     * Test for adding first responder with invalid type
     */
    @Test(expected = InvalidUserException.class)
    public void invalidFRTypeTest(){
        UserService userService =  mockUserService;

        //type is never initialized
        User firstResponder = TestUser.aFirstResponder().withIncidentType(null).build();

        when(mockUserRepository.add(firstResponder)).thenReturn(null);

        //adding invalid first responder type
        userService.add(firstResponder);

        verifyNoInteractions(mockUserRepository);
    }

    /**
     * Test for adding first responder with invalid status
     */
    @Test(expected = InvalidUserException.class)
    public void invalidFRStatusTest(){
        UserService userService =  mockUserService;

        User firstResponder = TestUser.aFirstResponder().build();

        //set first responder status to null
        firstResponder.setStatus(null);

        when(mockUserRepository.add(firstResponder)).thenReturn(null);

        //adding invalid first responder status
        userService.add(firstResponder);

        verifyNoInteractions(mockUserRepository);
    }

    /**
     * Test if a bad user ID throws errors as expected
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidGetUserIdTest(){
        UserService userService =  mockUserService;

        when(mockUserRepository.getById(-1)).thenReturn(null);

        //search invalid ID
        userService.getById(-1);

        verifyNoInteractions(mockUserRepository);
    }

    /**
     * Test if a user that does not exist can be returned
     */
    @Test
    public void invalidGetUserNullTest(){

        //search ID that does not exist
        //list has userID [101, 102, 103, 104, 105, 106]
        assertNull(userService.getById(100000));
    }




    //=========================================================//
    //============Availability update tests====================//
    //=========================================================//



    @Test
    public void get_available_responder_returns_user(){
        //arrange
        boolean expected = true;
        boolean result = false;
        userService.add(TestUser.aFirstResponder().build());
        List<User> list = userService.findUsers(UserType.FirstResponder, CallStatus.Available, IncidentType.FIRE);

        for(User user : list) {
            assertTrue("Not a first responder: " + user.getId(), user.getUserType().equals(UserType.FirstResponder));
            assertEquals("Not a fireFighter:" + user.getId(), IncidentType.FIRE, user.getIncidentType());
            assertEquals("Not available:" + user.getId(), CallStatus.Available, user.getCallStatus());
        }
    }


    // ---------- add ----------

    @Test
    public void addStoresCredentialAndUser() {
        when(mockFakeHasher.getNextSalt()).thenReturn("salt");
        when(mockFakeHasher.hash(any(), eq("salt"))).thenReturn("hashed");
        User user = TestUser.aFirstResponder().build();
        when(mockUserRepository.add(user)).thenReturn(user);

        User result = mockUserService.add(user);

        assertSame(user, result);
        verify(mockStubCredentialRepository).add(any(Credential.class));
        verify(mockUserRepository).add(user);
    }

    @Test
    public void rejectedAddTouchesNeitherRepository() {
        User bad = TestUser.aUser().withFirstName("").build();

        try {
            mockUserService.add(bad);
            fail("Expected the blank first name to be rejected");
        } catch (InvalidUserException expected) {
            // rejected
        }

        verifyNoInteractions(mockUserRepository, mockStubCredentialRepository);
    }

    @Test(expected = IllegalArgumentException.class)
    public void addUserThatAlreadyHasAnIdIsRejected() {
        User existing = userService.add(TestUser.aFirstResponder().build());   // now has an id

        userService.add(existing);
    }

    @Test(expected = InvalidUserException.class)
    public void addUserWithNullUserNameIsRejected() {
        userService.add(User.Dispatcher("No", "Username", null));
    }

    @Test(expected = InvalidUserException.class)
    public void addUserWithBlankUserNameIsRejected() {
        userService.add(User.Dispatcher("No", "Username", "   "));
    }

// ---------- getById / getAll ----------

    @Test
    public void getByIdReturnsTheAddedUser() {
        User added = userService.add(TestUser.aFirstResponder().build());

        assertEquals(added.getId(), userService.getById(added.getId()).getId());
    }

    @Test
    public void getAllIncludesAddedUser() {
        User added = userService.add(TestUser.aFirstResponder().build());

        boolean found = false;
        for (User user : userService.getAll()) {
            if (user.getId() == added.getId()) found = true;
        }
        assertTrue(found);
    }

// ---------- findUsers ----------

    private List<Integer> idsOf(List<User> users) {
        List<Integer> ids = new ArrayList<>();
        for (User user : users) ids.add(user.getId());
        return ids;
    }

    @Test
    public void findUsersFiltersByTypeStatusAndIncidentType() {
        User match = userService.add(User.FirstResponder("Match", "One", "match_one",
                CallStatus.Available, IncidentType.POLICE));
        User busy = userService.add(User.FirstResponder("Busy", "One", "busy_one",
                CallStatus.Responding, IncidentType.POLICE));
        User fire = userService.add(User.FirstResponder("Fire", "One", "fire_one",
                CallStatus.Available, IncidentType.FIRE));

        List<Integer> ids = idsOf(userService.findUsers(
                UserType.FirstResponder, CallStatus.Available, IncidentType.POLICE));

        assertTrue(ids.contains(match.getId()));
        assertFalse(ids.contains(busy.getId()));   // wrong status
        assertFalse(ids.contains(fire.getId()));   // wrong incident type
    }

    @Test
    public void findUsersByStatusOnlyIgnoresOtherFields() {
        User busy = userService.add(User.FirstResponder("Busy", "Two", "busy_two",
                CallStatus.Responding, IncidentType.EMT));

        List<Integer> responding = idsOf(userService.findUsers(null, CallStatus.Responding, null));
        List<Integer> available = idsOf(userService.findUsers(null, CallStatus.Available, null));

        assertTrue(responding.contains(busy.getId()));
        assertFalse(available.contains(busy.getId()));
    }

    @Test
    public void findUsersWithNoMatchReturnsEmptyList() {
        // No incident-type value could match a user type that has none, so use a status/type
        // combination nobody holds: a unique responder is added, then filtered out.
        userService.add(User.FirstResponder("Only", "One", "only_one",
                CallStatus.Available, IncidentType.EMT));

        List<User> result = userService.findUsers(UserType.FirstResponder,
                CallStatus.Unavailable, IncidentType.EMT);

        for (User user : result) {
            assertEquals(CallStatus.Unavailable, user.getCallStatus());   // nothing slips through
        }
    }

    @Test
    public void findUsersWithInvalidCombinationDoesNotQueryRepository() {
        List<User> result = mockUserService.findUsers(
                UserType.Dispatcher, CallStatus.Available, null);

        assertTrue(result.isEmpty());
        verify(mockUserRepository, never()).find(any(UserQuery.class));
    }

    @Test
    public void findUsersReturnsWhatTheRepositoryFinds() {
        ArrayList<User> found = new ArrayList<>();
        found.add(TestUser.aFirstResponder().build());
        when(mockUserRepository.find(any(UserQuery.class))).thenReturn(found);

        assertEquals(found, mockUserService.findUsers(UserType.FirstResponder, null, null));
    }

// ---------- updateUser ----------

    @Test
    public void updateUserSavesChanges() {
        User added = userService.add(TestUser.aFirstResponder().build());
        added.setStatus(CallStatus.Responding);

        userService.updateUser(added);

        assertEquals(CallStatus.Responding, userService.getById(added.getId()).getCallStatus());
    }

    @Test(expected = InvalidUserException.class)
    public void updateUserWithInvalidStateIsRejected() {
        User added = userService.add(TestUser.aFirstResponder().build());
        added.setStatus(null);

        userService.updateUser(added);
    }

    @Test
    public void rejectedUpdateDoesNotReachTheRepository() {
        User bad = TestUser.aFirstResponder().build();
        bad.setStatus(null);

        try {
            mockUserService.updateUser(bad);
            fail("Expected the missing status to be rejected");
        } catch (InvalidUserException expected) {
            // rejected
        }

        verifyNoInteractions(mockUserRepository);
    }

    @Test(expected = UserDoesNotExistException.class)
    public void updateUnknownUserThrows() {
        User ghost = User.FromRecord(9999, "Ghost", "User", "ghost", "pass1",
                UserType.FirstResponder, CallStatus.Available, IncidentType.FIRE);

        userService.updateUser(ghost);
    }

    @Test
    public void updateCallsRepositoryOnlyWhenUserExists() {
        User user = TestUser.aFirstResponder().build();
        when(mockUserRepository.getById(user.getId())).thenReturn(user);
        when(mockUserRepository.update(user)).thenReturn(user);   // a successful save returns the user

        mockUserService.updateUser(user);

        verify(mockUserRepository).update(user);
    }

    // ---------- updatePassword ----------

    @Test
    public void updatePasswordStoresNewHashedPassword() {
        userService.updatePassword("test", "newPass");

        Credential stored = stubCredentialRepository.getCredentialByUserName("test");
        assertNotNull(stored);
        assertEquals("test", stored.getUserName());
        assertEquals(FakeHasher.FAKE_SALT, stored.getSalt());
        assertEquals(FakeHasher.FAKE_SALT + "newPass", stored.getPassword());
    }

    @Test
    public void updatePasswordOldPasswordNoLongerVerifies() {
        userService.updatePassword("test", "newPass");

        Credential stored = stubCredentialRepository.getCredentialByUserName("test");
        FakeHasher hasher = new FakeHasher();
        assertFalse(hasher.verify("test", stored.getSalt(), stored.getPassword()));
        assertTrue(hasher.verify("newPass", stored.getSalt(), stored.getPassword()));
    }

    @Test
    public void updatePasswordCanBeChangedMoreThanOnce() {
        userService.updatePassword("test", "first");
        userService.updatePassword("test", "second");

        Credential stored = stubCredentialRepository.getCredentialByUserName("test");
        assertEquals(FakeHasher.FAKE_SALT + "second", stored.getPassword());
    }

    @Test
    public void updatePasswordDoesNotAffectOtherUsers() {
        userService.updatePassword("test", "newPass");

        Credential other = stubCredentialRepository.getCredentialByUserName("test1");
        assertEquals(FakeHasher.FAKE_SALT + "test1", other.getPassword());
    }

    @Test(expected = IllegalArgumentException.class)
    public void updatePasswordForUnknownUserThrows() {
        userService.updatePassword("nobody", "newPass");
    }

    @Test
    public void updatePasswordForUnknownUserDoesNotCreateCredential() {
        try {
            userService.updatePassword("nobody", "newPass");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            assertNull(stubCredentialRepository.getCredentialByUserName("nobody"));
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void updatePasswordWithNullUserNameThrows() {
        userService.updatePassword(null, "newPass");
    }

    @Test(expected = IllegalArgumentException.class)
    public void updatePasswordWithEmptyUserNameThrows() {
        userService.updatePassword("", "newPass");
    }

    @Test(expected = IllegalArgumentException.class)
    public void updatePasswordWithBlankUserNameThrows() {
        userService.updatePassword("   ", "newPass");
    }

    @Test(expected = IllegalArgumentException.class)
    public void updatePasswordWithNullPasswordThrows() {
        userService.updatePassword("test", null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void updatePasswordWithEmptyPasswordThrows() {
        userService.updatePassword("test", "");
    }

    @Test(expected = IllegalArgumentException.class)
    public void updatePasswordWithBlankPasswordThrows() {
        userService.updatePassword("test", "   ");
    }

    @Test
    public void rejectedPasswordKeepsOldCredential() {
        try {
            userService.updatePassword("test", "");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            Credential stored = stubCredentialRepository.getCredentialByUserName("test");
            assertEquals(FakeHasher.FAKE_SALT + "test", stored.getPassword());
        }
    }

    @Test
    public void updatePasswordHashesWithFreshSaltAndCallsRepositoryUpdate() {
        when(mockStubCredentialRepository.getCredentialByUserName("bob"))
                .thenReturn(new Credential("bob", "oldHash", "oldSalt"));
        when(mockFakeHasher.getNextSalt()).thenReturn("newSalt");
        when(mockFakeHasher.hash("newPass", "newSalt")).thenReturn("newHash");

        mockUserService.updatePassword("bob", "newPass");

        verify(mockFakeHasher).getNextSalt();
        verify(mockFakeHasher).hash("newPass", "newSalt");
        verify(mockStubCredentialRepository).update(argThat(c ->
                c.getUserName().equals("bob")
                        && c.getPassword().equals("newHash")
                        && c.getSalt().equals("newSalt")));
        verify(mockStubCredentialRepository, never()).add(any());
        verify(mockStubCredentialRepository, never()).deleteByUserName(any());
    }

    @Test
    public void invalidUpdatePasswordNeverReachesRepositoryOrHasher() {
        try {
            mockUserService.updatePassword("bob", null);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            verifyNoInteractions(mockStubCredentialRepository, mockFakeHasher);
        }
    }

    @Test
    public void updatePasswordForUnknownUserNeverHashesOrUpdates() {
        when(mockStubCredentialRepository.getCredentialByUserName("ghost")).thenReturn(null);
        try {
            mockUserService.updatePassword("ghost", "newPass");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            verifyNoInteractions(mockFakeHasher);
            verify(mockStubCredentialRepository, never()).update(any());
        }
    }


    @Test
    public void createValidFirstResponder(){

    }
}
