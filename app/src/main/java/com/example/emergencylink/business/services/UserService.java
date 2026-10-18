package com.example.emergencylink.business.services;

import com.example.emergencylink.Exceptions.IdDoesNotExist;
import com.example.emergencylink.data.fake.UserStubRepository;
import com.example.emergencylink.data.interfaces.UserRepository;
import com.example.emergencylink.objects.User;

import java.util.ArrayList;

/**
 * Service class bridged the user object class and the persistence layer
 */
public class UserService implements Service<User> {

    private final UserRepository repo;      //user persistence

    /**
     * Constructor to instantiate user services repo
     */
    public UserService(){
        this.repo =  new UserStubRepository();
    }

    /**
     * fetch an object with a given id from persistence
     *
     * @param id id of object
     * @return object with the given id, otherwise null
     * @throws IllegalArgumentException with invalid id
     * @throws IdDoesNotExist when no user is found
     */
    @Override
    public User getById(int id) {

        //id validation
        if(id == User.InvalidId) throw argErrorHelper("User ID is invalid");

        //search repo by ID for user
        User user = repo.getById(id);

        //validate that a user is found
        if(user == null) throw new IdDoesNotExist("User ID does not exists");

        return user;
    }

    /**
     * fetch all created objects from persistence
     *
     * @return list containing all objects
     */
    @Override
    public ArrayList<User> getAll() {
        return repo.getAll();
    }

    /**
     * Add object to persistence
     *
     * @param user object to add
     * @return added object if successful
     * @throws IllegalArgumentException with invalid id
     */
    @Override
    public User add(User user) {

        //user validation
        validateUser(user);

        //add to repo and return the object that was added
        return repo.add(user);
    }

    /**Helper method to validate users
     * @param user user to validate
     * @throws IllegalArgumentException with invalid objects
     */
    private void validateUser(User user){
        if(user == null) throw argErrorHelper("User cannot be null");
        if(user.getId() == User.InvalidId) throw argErrorHelper("User ID is invalid");
        if(user.getFName().isEmpty()) throw argErrorHelper("User first name cannot be empty string");
        if(user.getFName() == null) throw argErrorHelper("User first name cannot be null");
        if(user.getLName().isEmpty()) throw argErrorHelper("User last name cannot be empty string");
        if(user.getLName() == null) throw argErrorHelper("User last name cannot be null");
        if(user.getUserType() == null) throw argErrorHelper("User type cannot be null");

        //validate subclass components
        //throw IllegalArgumentException
        user.validateUser();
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
