package com.example.emergencylink.persistence.interfaces;
import com.example.emergencylink.objects.User;
import java.util.ArrayList;
import java.util.List;

import com.example.emergencylink.persistence.query.UserQuery;

/**
 * Defines repository operations for managing and searching users.
 */
public interface UserRepository extends Repository<User> {

    /**
     * Adds a user to the repository.
     *
     * @param user the user to add
     * @return the added user
     */
    User add(User user);

    /**
     * Retrieves a user by their ID.
     *
     * @param id the user ID
     * @return the matching user
     */
    User getById(int id);

    /**
     * Retrieves all users from the repository.
     *
     * @return a list of all users
     */
    ArrayList<User> getAll();

    /**
     * Finds users matching the provided search criteria.
     *
     * @param query the criteria used to filter users
     * @return a list of matching users
     */
    List<User> find(UserQuery query);

    /**
     * Updates an existing user.
     *
     * @param user the user containing updated information
     * @return the updated user
     */
    User update(User user);
}