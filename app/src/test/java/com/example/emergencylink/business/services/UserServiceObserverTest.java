package com.example.emergencylink.business.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.emergencylink.Exceptions.UserAlreadyExistsException;
import com.example.emergencylink.Exceptions.UserDoesNotExistException;
import com.example.emergencylink.business.util.PasswordHasher;
import com.example.emergencylink.business.util.UserObserver;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.persistence.interfaces.CredentialRepository;
import com.example.emergencylink.persistence.interfaces.UserRepository;
import com.example.emergencylink.persistence.query.UserQuery;
import com.example.emergencylink.testutil.TestUser;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

public class UserServiceObserverTest {

    private UserRepository userRepo;
    private PasswordHasher hasher;
    private UserService service;
    private Recorder recorder;

    @Before
    public void setUp() {
        userRepo = mock(UserRepository.class);
        hasher = mock(PasswordHasher.class);
        CredentialRepository credsRepo = mock(CredentialRepository.class);
        when(hasher.getNextSalt()).thenReturn("salt");
        when(hasher.hash(any(), any())).thenReturn("hashed");
        service = new UserService(userRepo, hasher, credsRepo);
        recorder = new Recorder();
        service.addObserver(recorder);
    }

    // ---------- add ----------

    @Test
    public void addNotifiesObserversWithTheSavedUser() {
        User user = TestUser.aFirstResponder().build();
        when(userRepo.add(user)).thenReturn(user);

        service.add(user);

        assertEquals(List.of(user), recorder.updated);
    }

    @Test
    public void addDoesNotNotifyWhenTheUsernameIsTaken() {
        User user = TestUser.aFirstResponder().build();
        // The duplicate check finds someone with that name.
        when(userRepo.find(any(UserQuery.class))).thenReturn(new ArrayList<>(List.of(user)));

        assertThrows(UserAlreadyExistsException.class, () -> service.add(user));

        assertTrue(recorder.updated.isEmpty());
    }

    @Test
    public void addDoesNotNotifyWhenTheRepositoryReturnsNothing() {
        User user = TestUser.aFirstResponder().build();
        when(userRepo.add(user)).thenReturn(null);

        service.add(user);

        assertTrue(recorder.updated.isEmpty());
    }

    // ---------- updateUser ----------

    @Test
    public void updateUserNotifiesObserversAfterASuccessfulSave() {
        User user = TestUser.aFirstResponder().build();
        when(userRepo.getById(user.getId())).thenReturn(user);
        when(userRepo.update(user)).thenReturn(user);

        service.updateUser(user);

        assertEquals(List.of(user), recorder.updated);
    }

    @Test
    public void updateUserDoesNotNotifyWhenTheSaveFails() {
        User user = TestUser.aFirstResponder().build();
        when(userRepo.getById(user.getId())).thenReturn(user);
        when(userRepo.update(user)).thenReturn(null);

        assertThrows(IllegalStateException.class, () -> service.updateUser(user));

        assertTrue(recorder.updated.isEmpty());
    }

    @Test
    public void updateUserDoesNotNotifyWhenTheUserDoesNotExist() {
        User user = TestUser.aFirstResponder().build();
        when(userRepo.getById(user.getId())).thenReturn(null);

        assertThrows(UserDoesNotExistException.class, () -> service.updateUser(user));

        assertTrue(recorder.updated.isEmpty());
    }

    // ---------- registering ----------

    @Test
    public void aRemovedObserverIsNotNotified() {
        service.removeObserver(recorder);
        User user = TestUser.aFirstResponder().build();
        when(userRepo.getById(user.getId())).thenReturn(user);
        when(userRepo.update(user)).thenReturn(user);

        service.updateUser(user);

        assertTrue(recorder.updated.isEmpty());
    }

    @Test
    public void addingTheSameObserverTwiceNotifiesItOnce() {
        service.addObserver(recorder);   // already added in setUp
        User user = TestUser.aFirstResponder().build();
        when(userRepo.getById(user.getId())).thenReturn(user);
        when(userRepo.update(user)).thenReturn(user);

        service.updateUser(user);

        assertEquals(1, recorder.updated.size());
    }

    @Test
    public void addingANullObserverIsIgnored() {
        service.addObserver(null);
        User user = TestUser.aFirstResponder().build();
        when(userRepo.getById(user.getId())).thenReturn(user);
        when(userRepo.update(user)).thenReturn(user);

        service.updateUser(user);

        assertEquals(1, recorder.updated.size());
    }

    // ---------- helpers ----------

    private static class Recorder implements UserObserver {
        final List<User> updated = new ArrayList<>();

        @Override
        public void onUserUpdated(User user) {
            updated.add(user);
        }
    }
}