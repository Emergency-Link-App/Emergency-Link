package com.example.emergencylink.business.services;

import com.example.emergencylink.Exceptions.IdAlreadyExists;
import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.Exceptions.UserTypeMismatchException;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.persistence.interfaces.UserRepository;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.FirstResponder;
import com.example.emergencylink.persistence.interfaces.UserRepository;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.persistence.query.UserQuery;

import java.util.ArrayList;
import java.util.List;

/**
 * Service class bridged the user object class and the persistence layer
 */
public class UserService {

    private final UserRepository userRepo;      //user persistence

    //constructor
    public UserService(UserRepository repo){
        this.userRepo = repo;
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
        if(id == User.InvalidId) throw argErrorHelper("User ID is invalid");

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

        //user validation
        validateUser(user);

        boolean emptyList = getAll().isEmpty();

        //check if userId already exists in persistence
        if(!emptyList && getById(user.getId()) != null) throw new IdAlreadyExists("UserId already exists");

        //add to repo and return the object that was added
        return userRepo.add(user);
    }

    /**Update a users details in persistence
     * @param user user to update
     * @return user that was updated
     * @throws IllegalArgumentException with invalid id
     * @throws InvalidIdException when userID does not exist in persistence
     */
    public User update(User user){

        //user validation
        validateUser(user);

        //check if user exists
        if(getById(user.getId()) == null) throw new InvalidIdException("UserID does not exists");

        //update the user then return the updated user
        return userRepo.update(user);
    }

    //TODO: no way to know if delete went through
    /**delete user with a given ID from persistence
     * @param id id of user to delete
     * @throws IllegalArgumentException on invalid ID
     */
    public void delete(int id){

        if(id < 0) throw new IllegalArgumentException("userID must be greater than 0");

        this.userRepo.deleteById(id);
    }

    /**Update a users availability in persistance using update
     * @param user user to update
     * @return user that was updated
     * @throws IllegalArgumentException with invalid id
     * @throws InvalidIdException when userID does not exist in persistence
     * @throws UserTypeMismatchException when user is not an instance of FirstResponder
     */
    public User updateFirstResponderAvailability(User user, CallStatus status){

        //parameters validation
        validateUser(user);
        //TODO: Maybe make this return a shallow copy so that we don't accidentally update the user and also that makes logging easy
        User reqUser = getById(user.getId());
        if(reqUser == null) throw new InvalidIdException("UserID does not exists");
        if (status == null) {throw new IllegalArgumentException("Status cannot be null");}

        if (!(user instanceof FirstResponder) || !(reqUser instanceof FirstResponder)) {throw new UserTypeMismatchException();}
        ((FirstResponder) reqUser).setStatus(status);

        return update(reqUser);
    }

    public List<User> getAvailableResponders(IncidentType type){
        UserQuery query = UserQuery.builder()
                .userType(UserType.FirstResponder)
                .status(CallStatus.Available)
                .incidentType(type)
                .build();
        return userRepo.find(query);
    }


    /**Helper method to validate users
     * @param user user to validate
     * @throws IllegalArgumentException with invalid objects
     * @throws InvalidIdException with invalid id
     */
    private void validateUser(User user){

        //make sure object is not null
        if(user == null) throw argErrorHelper("User cannot be null");

        //extract names
        String fName = user.getFName();
        String lName = user.getLName();

        //validate attr
        if(user.getId() == User.InvalidId) throw new InvalidIdException("UserID must be greater than 0");
        if(fName == null) throw argErrorHelper("User first name cannot be null");
        if(lName == null) throw argErrorHelper("User last name cannot be null");
        if(fName.trim().isEmpty()) throw argErrorHelper("User first name cannot be empty string or space");
        if(lName.trim().isEmpty()) throw argErrorHelper("User last name cannot be empty string or space");
        if(user.getUserType() == null) throw argErrorHelper("User type cannot be null");

        //TODO: discuss max string lengths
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
