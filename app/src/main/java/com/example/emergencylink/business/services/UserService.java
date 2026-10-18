package com.example.emergencylink.business.services;

import com.example.emergencylink.objects.User;

import java.util.ArrayList;

public class UserService implements Service<User> {
    /**
     * fetch an object with a given id from persistence
     *
     * @param id id of object
     * @return object with the given id, otherwise null
     * @throws IllegalArgumentException with invalid id
     */
    @Override
    public User getById(int id) {
        return null;
    }

    /**
     * fetch all created objects from persistence
     *
     * @return list containing all objects
     */
    @Override
    public ArrayList<User> getAll() {
        return null;
    }

    /**
     * Add object to persistence
     *
     * @param obj object to add
     * @return added object if successful
     * @throws IllegalArgumentException with invalid objects
     */
    @Override
    public User add(User obj) {
        return null;
    }

}
