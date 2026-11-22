package com.example.emergencylink.persistence.interfaces;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.persistence.query.IncidentQuery;

import java.util.ArrayList;
import java.util.List;

/**
 * Defines operations for storing, retrieving, updating, and deleting incidents.
 * Also supports querying incidents using different search criteria.
 */
public interface IncidentRepository extends Repository<Incident>, Queryable<Incident, IncidentQuery> {

    /**
     * Adds a new incident.
     *
     * @param incident the incident to add
     * @return the added incident
     */
    Incident add(Incident incident);

    /**
     * Retrieves an incident by its ID.
     *
     * @param id the incident ID
     * @return the matching incident
     */
    Incident getById(int id);

    /**
     * Retrieves all incidents.
     *
     * @return a list of all incidents
     */
    ArrayList<Incident> getAll();

    /**
     * Finds incidents matching the specified query.
     *
     * @param query the search criteria
     * @return a list of matching incidents
     */
    List<Incident> find(IncidentQuery query);

    /**
     * Finds incidents assigned to a specific user.
     *
     * @param id the user's ID
     * @param limit the maximum number of results, or null for no limit
     * @return a list of matching incidents
     */
    List<Incident> findByUserID(int id, Integer limit);

    /**
     * Updates an existing incident.
     *
     * @param incident the incident containing updated information
     * @return the updated incident
     */
    Incident update(Incident incident);

    /**
     * Deletes an incident by its ID.
     *
     * @param id the ID of the incident to delete
     * @return true if the incident was deleted
     */
    boolean delete(int id);
}