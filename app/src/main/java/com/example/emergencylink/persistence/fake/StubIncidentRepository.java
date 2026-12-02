package com.example.emergencylink.persistence.fake;
import com.example.emergencylink.objects.IncidentComparators;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.persistence.interfaces.IncidentRepository;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.persistence.query.IncidentQuery;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Stub implementation of IncidentRepository that stores incidents in memory.
 * Used for testing and development without requiring a permanent data source.
 */
public class StubIncidentRepository implements IncidentRepository {
    private final ArrayList<Incident> incidents;
    private int lastId;

    /**
     * Initializes the repository and loads sample incidents.
     */
    public StubIncidentRepository(){
        this.incidents = new ArrayList<>();
        this.lastId = 0;

        setupFakeData();
    }

    /**
     * Adds an incident and assigns it the next available ID.
     *
     * @param incident the incident to add
     * @return the incident with its assigned ID
     */
    @Override
    public Incident add(Incident incident){
        this.incidents.add(incident);
        incident.setId(++lastId);
        return incident;
    }

    /**
     * Deletes an incident using its ID.
     *
     * @param id the ID of the incident to delete
     * @return true if an incident was removed, false otherwise
     */
    @Override
    public boolean delete(int id) {
        return incidents.removeIf(i -> i.getId() == id);
    }


    /**
     * Retrieves an incident by its ID.
     *
     * @param id the ID of the incident to retrieve
     * @return a copy of the incident, or null if it does not exist
     */
    @Override
    public Incident getById(int id) {
        for(Incident incident : incidents){
            if(incident.getId()==id) {
                return new Incident(incident);
            }
        }
        return null;
    }

    /**
     * Retrieves all incidents stored in the repository.
     *
     * @return a list containing copies of all incidents
     */
    @Override
    public ArrayList<Incident> getAll() {
        return cloneList();
    }

    /**
     * Finds incidents matching the provided query criteria.
     * Applies the requested sorting and result limit when specified.
     *
     * @param query the query containing the search criteria
     * @return a list of incidents matching the query
     */
    @Override
    public List<Incident> find(IncidentQuery query) {
        Predicate<Incident> p = incident -> true;

        if(query.getId() > Incident.NEW_ID){
            p = p.and(incident-> query.getId() == incident.getId());
        }
        if(query.getTitle() != null){
            p = p.and(incident-> query.getTitle().equals(incident.getTitle()));
        }
        if(query.getDescription() != null){
            p = p.and(incident-> query.getDescription().equals(incident.getDescription()));
        }
        if(query.getLocation() != null){
            p = p.and(incident-> query.getLocation().equals(incident.getLocation()));
        }
        if(query.getStatus() != null){
            p = p.and(incident-> query.getStatus() == incident.getStatus());
        }
        if(query.getType() != null){
            p = p.and(incident-> query.getType() == incident.getType());
        }
        if(query.getPriority() != null){
            p = p.and(incident-> query.getPriority() == incident.getPriority());
        }
        if(!query.getAssignedResponders().isEmpty()){
            p = p.and(incident -> incident.getAssignedResponders().stream()
                    .anyMatch(query.getAssignedResponders()::contains));
        }
        if(query.getCreated() != null){
            p = p.and(incident -> query.getCreated().equals(incident.getCreated()));
        }
        if(query.getUpdated() != null){
            p = p.and(incident -> query.getUpdated().equals(incident.getUpdated()));
        }

        Stream<Incident> result = incidents.stream()
                .filter(p)
                .map(Incident::new)
                .sorted(IncidentComparators.forSort(query.getSort()));
        if (query.getLimit() != null) {
            result = result.limit(query.getLimit());
        }
        return result.collect(Collectors.toList());
    }

    /**
     * Finds incidents assigned to a specific first responder.
     *
     * @param id the ID of the first responder
     * @param limit the maximum number of incidents to return, or null for no limit
     * @return a list of incidents assigned to that responder
     */
    public List<Incident> findByUserID(int id, Integer limit){
        Predicate<Incident> p = incident -> true;

        p = p.and(incident-> incident.getAssignedResponders().stream().anyMatch(i -> i == id));

        Stream<Incident> result = incidents.stream().filter(p);

        if(limit != null) result = result.limit(limit);

        return result.collect(Collectors.toList());
    }


    /**
     * Replaces an existing incident with its updated version.
     *
     * @param incident the incident containing the updated information
     * @return the updated incident, or null if no matching incident exists
     */
    @Override
    public Incident update(Incident incident) {
        for (int i = 0; i < incidents.size(); i++) {
            if (incidents.get(i).getId() == incident.getId()) {
                incidents.set(i, incident);
                return incident;
            }
        }
        return null;
    }

    /**
     * Creates a deep copy of the incident list.
     *
     * @return a new ArrayList containing copies of the stored incidents
     */
    private ArrayList<Incident> cloneList(){
        ArrayList<Incident> newList = new ArrayList<>();
        for(Incident incident : incidents){
            newList.add(new Incident(incident));
        }
        return newList;
    }

    // Adds sample incidents for testing and development.
    private void setupFakeData(){
        // Incident with no first responders.
        this.add(new Incident( "Test Title", "Test description", "151 GREENWAY CRES E Unit 58",
                IncidentStatus.IN_PROGRESS, IncidentType.FIRE,IncidentPriority.HIGH));

        // Incident with first responders.
        Incident test = new Incident("Test 2", "Test Incident with first responders","315 CHANCELLOR MATHESON RD", IncidentStatus.IN_PROGRESS
                ,IncidentType.EMT, IncidentPriority.HIGH);
        test.addAssignedResponder(4);
        this.add(test);
    }

}