package com.example.emergencylink.persistence.interfaces;
import java.util.ArrayList;

/**
 * Generic interface defining basic repository operations.
 *
 * @param <T> the type of objects stored in the repository
 */
public interface Repository<T> {

    /**
     * Adds an object to the repository.
     *
     * @param object the object to add
     * @return the added object
     */
    T add(T object);

    /**
     * Retrieves an object by its ID.
     *
     * @param id the ID of the object
     * @return the matching object
     */
    T getById(int id);

    /**
     * Retrieves all objects from the repository.
     *
     * @return a list of all stored objects
     */
    ArrayList<T> getAll();

    /**
     * Updates an existing object.
     *
     * @param object the object containing updated information
     * @return the updated object
     */
    T update(T object);
}