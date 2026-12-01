package com.example.emergencylink.business.services;

import com.example.emergencylink.Exceptions.UserAlreadyExistsException;
import com.example.emergencylink.Exceptions.UserDoesNotExistException;
import com.example.emergencylink.Exceptions.ValidationException;
import com.example.emergencylink.business.util.PasswordHasher;
import com.example.emergencylink.business.util.Strings;
import com.example.emergencylink.business.util.UserObserver;
import com.example.emergencylink.business.validators.UserValidator;
import com.example.emergencylink.objects.Credential;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.persistence.interfaces.CredentialRepository;
import com.example.emergencylink.persistence.interfaces.UserRepository;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.persistence.query.UserQuery;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Handles the rules for users: validating a user's data, saving users, and keeping each user's
 * login credentials (salt and hashed password) in step with the user record.
 * It sits between the user object and the persistence layer.
 */
public class UserService {

    private final UserRepository userRepo;          // stores users
    private final UserValidator userValidator;      // checks a user's data
    private final PasswordHasher passwordHasher;    // creates salts and hashes passwords
    private final CredentialRepository credsRepo;   // stores salts and hashed passwords
    private final List<UserObserver> observers = new CopyOnWriteArrayList<>(); // CopyOnWriteArrayList safety net

    /**
     * Creates the service.
     * @param repo where users are stored
     * @param hasher used to create a salt and hash a password when credentials are saved
     * @param credsRepo where credentials are stored
     */
    public UserService(UserRepository repo, PasswordHasher hasher, CredentialRepository credsRepo){
        this.userRepo = repo;
        this.userValidator = new UserValidator();
        this.passwordHasher = hasher;
        this.credsRepo = credsRepo;
    }

    /**
     * Fetch a user with a given id from persistence.
     *
     * @param id id of the user
     * @return the user with the given id, otherwise null
     * @throws IllegalArgumentException if the id is invalid (-1 or lower)
     */
    public User getById(int id) {

        //id validation
        if(id <= User.InvalidId) throw argErrorHelper("User ID is invalid");

        //search repo by ID for user
        return userRepo.getById(id);
    }

    /**
     * Fetch all users from persistence.
     *
     * @return list containing all users
     */
    public ArrayList<User> getAll() {
        return userRepo.getAll();
    }

    /**
     * Adds a user to persistence after validating it, and saves a credential (a new salt and the
     * hashed password) for the user if a password was given. A user with a blank password is
     * saved without a credential and cannot log in.
     * Usernames are unique; observers are notified after the user is saved
     *
     * @param user the user to add; must not have an id yet
     * @return the added user
     * @throws IllegalArgumentException if the user is null or already has an id (use update)
     * @throws UserAlreadyExistsException if the username is already taken
     * @throws ValidationException if the user's data is invalid
     */
    public User add(User user) {
        if(user ==null){
            throw new IllegalArgumentException("User must not be null");
        }
        //user validation
        userValidator.validateOrThrow(user);
        if(user.getId()!=User.NEW_ID){
            throw new IllegalArgumentException("User already has been assigned an id, use update");
        }
        // Usernames are unique: reject a taken name before saving the user or its credential.
        if (userNameTaken(user.getUserName())) {
            throw new UserAlreadyExistsException(user.getUserName());
        }
        User added = userRepo.add(user);
        if(!Strings.isBlank(user.getPassword())){
            String salt = passwordHasher.getNextSalt();
            String hashedPassword = passwordHasher.hash(user.getPassword(),salt);
            Credential credential = new Credential(user.getUserName(), hashedPassword, salt);
            credsRepo.add(credential);
        }

        // A new user can change the responder count and availability, so notify.
        if (added != null) {
            for (UserObserver o : observers) {
                o.onUserUpdated(added);
            }
        }

        //add to repo and return the object that was added
        return added;
    }

    /**
     * Finds users matching the given filters. A null filter means "don't filter on this".
     * @param userType only include this type of user, or null for any
     * @param status only include responders with this call status, or null for any
     * @param incidentType only include responders for this incident type, or null for any
     * @return the matching users; also an empty list if the combination of filters is invalid
     */
    public List<User> findUsers(UserType userType, CallStatus status, IncidentType incidentType) {
        UserQuery.Builder builder = UserQuery.builder()
                .userType(userType)
                .status(status)
                .incidentType(incidentType);

        if (!builder.validate().isEmpty()) {
            return new ArrayList<>();
        }

        return userRepo.find(builder.build());
    }

    /**
     * Saves changes to an existing user. If the username changed, the user's credential is
     * renamed to match so the user can still log in. Observers are notified after a successful save.
     * @param user the edited user; its id must match a stored user
     * @throws ValidationException if the user's data is invalid
     * @throws UserDoesNotExistException if no user has that id
     * @throws IllegalArgumentException if the user is null
     * @throws UserAlreadyExistsException if the username changed to one that is already taken
     * @throws IllegalStateException if the repository could not save the user
     */
    public void updateUser(User user) throws ValidationException , UserDoesNotExistException {
        if (user == null) {
            throw new IllegalArgumentException("User must not be null");
        }
        userValidator.validateOrThrow(user);
        User found = userRepo.getById(user.getId());
        if(found == null){
            throw new UserDoesNotExistException(user.getId());
        }

        boolean renamed = !user.getUserName().equals(found.getUserName());

        // A rename must not take a username that already belongs to someone else.
        // Checked before anything is saved, so a rejection changes nothing.
        if (renamed && userNameTaken(user.getUserName())) {
            throw new UserAlreadyExistsException(user.getUserName());
        }

        // The repository returns null if nothing was updated; don't carry on as if it worked.
        if (userRepo.update(user) == null) {
            throw new IllegalStateException("User could not be saved");
        }

        if (renamed) {
            credsRepo.renameCredential(found.getUserName(), user.getUserName());
        }
        //notify
        for (UserObserver o : observers) {
            o.onUserUpdated(user);
        }
    }

    /**
     * Sets a new password for an existing username by saving a fresh salt and hash.
     * It does not check the old password or who is asking; the caller has to make sure the
     * person is allowed to change this password.
     * @param userName the user whose password changes
     * @param password the new password
     * @throws IllegalArgumentException if the username or password is blank, or no credential
     *         exists for the username
     */
    public void updatePassword(String userName, String password){
        if(Strings.isBlank(userName)){
            throw new IllegalArgumentException("User name must not be empty or null");
        }
        if(Strings.isBlank(password)){
            throw new IllegalArgumentException("Password must not be empty or null");
        }
        if(credsRepo.getCredentialByUserName(userName) == null){
            throw new IllegalArgumentException("No credential exists for user name: " + userName);
        }

        String salt = passwordHasher.getNextSalt();
        String hashedPassword = passwordHasher.hash(password, salt);
        Credential newCredential = new Credential(userName, hashedPassword, salt);

        credsRepo.update(newCredential);
    }

    /**
     * Registers an observer that will be told after every successful user save.
     * @param observer the observer to register;
     */
    public void addObserver(UserObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    /**
     * Stops an observer from receiving notifications.
     * @param observer the observer to remove
     */
    public void removeObserver(UserObserver observer) {
        observers.remove(observer);
    }

    /**
     * Helper method to throw the Illegal argument exception.
     * Cuts back on reps
     * @param msg logging message for the exception
     * @return an exception instance with the given message
     */
    private IllegalArgumentException argErrorHelper(String msg){
        return new IllegalArgumentException(msg);
    }

    /**
     * Checks whether a user with exactly this username already exists (case-sensitive, like login).
     * @param userName the name to look for
     * @return true if taken; false if free (or if the name is blank, which validation rejects anyway)
     */
    private boolean userNameTaken(String userName) {
        // A null or blank name would mean "no filter" in a query and match every user.
        if (Strings.isBlank(userName)) return false;

        UserQuery query = UserQuery.builder().userName(userName).limit(1).build();
        return !userRepo.find(query).isEmpty();
    }

}