package com.example.emergencylink.business.services;

import com.example.emergencylink.Exceptions.IdAlreadyExists;
import com.example.emergencylink.Exceptions.InvalidUserException;
import com.example.emergencylink.business.util.PasswordHasher;
import com.example.emergencylink.business.validators.UserCreationValidator;
import com.example.emergencylink.business.validators.UserValidator;
import com.example.emergencylink.objects.Credential;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.persistence.interfaces.CredentialRepository;
import com.example.emergencylink.persistence.interfaces.UserRepository;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.persistence.query.UserQuery;

import java.util.ArrayList;
import java.util.List;

/**
 * Service class bridged the user object class and the persistence layer
 */
public class UserService {

    private final UserRepository userRepo;
    private final UserValidator userValidator;
    private final UserCreationValidator creationValidator;
    private final PasswordHasher passwordHasher;
    private final CredentialRepository credsRepo;

    //constructor
    public UserService(UserRepository repo, PasswordHasher hasher, CredentialRepository credsRepo){
        this.userRepo = repo;
        this.userValidator = new UserValidator();
        this.creationValidator = new UserCreationValidator();
        this.passwordHasher = hasher;
        this.credsRepo = credsRepo;
    }

    /**
     * fetch an object with a given id from persistence
     *
     * @param id id of object
     * @return object with the given id, otherwise null
     * @throws IllegalArgumentException with invalid id
     */
    public User getById(int id) {

        //id validation
        if(id <= User.InvalidId) throw argErrorHelper("User ID is invalid");

        //search repo by ID for user
        return userRepo.getById(id);
    }

    /**
     * fetch all created objects from persistence
     *
     * @return list containing all objects
     */
    public ArrayList<User> getAll() {
        return userRepo.getAll();
    }

    /**
     * Add object to persistence
     *
     * @param user object to add
     * @return added object if successful
     * @throws IllegalArgumentException with invalid id
     * @throws IdAlreadyExists when userId already exists in the system
     * @throws InvalidUserException with invalid user inputs
     */
    public User add(User user) throws IllegalArgumentException, IdAlreadyExists, InvalidUserException {

        //user validation
        creationValidator.validateOrThrow(user);

        //check if user already has ID
        if(user.getId()!=User.NewId){
            throw new IllegalArgumentException("user already has been assigned an id, use update");
        }
        boolean emptyList = getAll().isEmpty();

        //check if userId already exists in persistence
        if(!emptyList && getById(user.getId()) != null) throw new IdAlreadyExists("UserId already exists");

        String salt = passwordHasher.getNextSalt();
        String hashedPassword = passwordHasher.hash(user.getPassword(),salt);
        Credential credential = new Credential(user.getUserName(), hashedPassword, salt);
        credsRepo.add(credential);

        //add to repo and return the object that was added
        return userRepo.add(user);
    }

    // Finds users matching the given filters. A null filter means "don't filter on this".
    public List<User> findUsers(UserType userType, CallStatus status, IncidentType incidentType) {
        // Only first responders have a status or incident type
        boolean responderOnlyFilter = status != null || incidentType != null;
        if (responderOnlyFilter && userType != null && userType != UserType.FirstResponder) {
            return new ArrayList<>();
        }

        UserQuery query = UserQuery.builder()
                .userType(userType)
                .status(status)
                .incidentType(incidentType)
                .build();
        return userRepo.find(query);
    }

    public void updateUser(User user){
        userValidator.validateOrThrow(user);
        userRepo.update(user);
    }


    /**
     * Creates a session token for newly created users
     * @param user to generate session token for
     * @return session token for user
     */
    public SessionToken createSessionToken(User user){

        return new SessionToken(user.getId()
                , user.getUserName()
                , user.getFirstName()
                , user.getLastName()
                , user.getUserType());
    }


    /**Helper method to throw the Illegal argument exception.
     * Cuts back on reps
     * @param msg logging message for the exception
     * @return an exception instance with the given message
     */
    private IllegalArgumentException argErrorHelper(String msg){
        return new IllegalArgumentException(msg);
    }

}
