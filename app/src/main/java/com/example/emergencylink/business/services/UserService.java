package com.example.emergencylink.business.services;

import com.example.emergencylink.Exceptions.IdAlreadyExists;
import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.business.validators.UserValidator;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.UserType;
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

    //constructor
    public UserService(UserRepository repo){
        this.userRepo = repo;
        this.userValidator = new UserValidator();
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
            //update this please.
            throw new IllegalArgumentException("Incident already has been assigned an id, use update");
        }
        boolean emptyList = getAll().isEmpty();

        //check if userId already exists in persistence
        if(!emptyList && getById(user.getId()) != null) throw new IdAlreadyExists("UserId already exists");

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


    /**Helper method to throw the Illegal argument exception.
     * Cuts back on reps
     * @param msg logging message for the exception
     * @return an exception instance with the given message
     */
    private IllegalArgumentException argErrorHelper(String msg){
        return new IllegalArgumentException(msg);
    }

}
