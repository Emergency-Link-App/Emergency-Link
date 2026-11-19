package com.example.emergencylink.business.services;

import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.Exceptions.UserDoesNotExistException;
import com.example.emergencylink.Exceptions.ValidationException;
import com.example.emergencylink.business.util.PasswordHasher;
import com.example.emergencylink.business.util.Strings;
import com.example.emergencylink.business.validators.UserCreationValidator;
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
     * @throws InvalidIdException with invalid id
     */
    public User add(User user) {
        if(user ==null){
            throw new IllegalArgumentException("User must not be null");
        }
        //TODO do not throw illegal arg exception.
        //user validation
        userValidator.validateOrThrow(user);
        if(user.getId()!=0){
            throw new IllegalArgumentException("User already has been assigned an id, use update");
        }

        String salt = passwordHasher.getNextSalt();
        String hashedPassword = passwordHasher.hash(user.getPassword(),salt);
        Credential credential = new Credential(user.getUserName(), hashedPassword, salt);
        User added = userRepo.add(user);
        credsRepo.add(credential);

        //add to repo and return the object that was added
        return added;
    }

    // Finds users matching the given filters. A null filter means "don't filter on this".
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
    public void updateUser(User user) throws ValidationException , UserDoesNotExistException {
        userValidator.validateOrThrow(user);
        User found = userRepo.getById(user.getId());
        if(found == null){
            throw new UserDoesNotExistException(user.getId());
        }

        userRepo.update(user);

        //Checking that the user name has changed and updating it. This has to be done after user is updated in the repo.
        if(!user.getUserName().equals(found.getUserName())){

            //SQL Repo should handle this but Stub doesn't.
            credsRepo.renameCredential(found.getUserName(), user.getUserName());
        }
    }
    //update the password for an existing username and password.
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

    /**Helper method to throw the Illegal argument exception.
     * Cuts back on reps
     * @param msg logging message for the exception
     * @return an exception instance with the given message
     */
    private IllegalArgumentException argErrorHelper(String msg){
        return new IllegalArgumentException(msg);
    }

}
