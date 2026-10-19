package com.example.emergencylink.business.services;

import java.util.ArrayList;

import com.example.emergencylink.Exceptions.IdAlreadyExists;

/**Interface for services with shared functionality.
 * Links objects to the persistence layer.
 * @param <T> class object to be serviced
 */
public interface Service<T> {
    /**fetch an object with a given id from persistence
     * @param id id of object
     * @return object with the given id, otherwise return null
     * @throws IllegalArgumentException with invalid id
     */
    public T getById(int id);

    /**fetch all created objects from persistence
     * @return list containing all objects
     */
    public ArrayList<T> getAll();

    /**Add object to persistence
     * @param obj object to add
     * @return added object if successful
     * @throws IllegalArgumentException with invalid objects
     * @throws IdAlreadyExists when I'd already exist in the system
     */
    public T add(T obj);
}
