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

public class StubIncidentRepository implements IncidentRepository {
    private final ArrayList<Incident> incidents;
    private int lastId;
    public StubIncidentRepository(){
        this.incidents = new ArrayList<>();
        this.lastId = 0;

        setupFakeData();
    }

    @Override
    public Incident add(Incident incident){
        this.incidents.add(incident);
        incident.setId(++lastId);
        return incident;
    }

    @Override
    public boolean delete(int id) {
        return incidents.removeIf(i -> i.getId() == id);
    }


    /**
     * retreives an incident by
     * @param id
     * @return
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
     * returns an interable object of lists.
     */
    @Override
    public ArrayList<Incident> getAll() {
        return cloneList();
    }

    /**
     * fetch a list of incidents based on a passed query
     * @param query to investigate
     * @return list of incidents that match the query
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
     * fetch all incidents assigned to a first responder (user)
     * @param id of first responder (user)
     * @param limit max number of entries, can be null
     * @return list containing incidents assigned to a first responder
     */
    public List<Incident> findByUserID(int id, Integer limit){
        Predicate<Incident> p = incident -> true;

        p = p.and(incident-> incident.getAssignedResponders().stream().anyMatch(i -> i == id));

        Stream<Incident> result = incidents.stream().filter(p);

        if(limit != null) result = result.limit(limit);

        return result.collect(Collectors.toList());
    }


    /**
     * Replaces the updated incident with the outdated incident
     * @param incident the incident with the updated attributes
     * @return incident the updated correct incident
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
     * Creates a deep copy of the arrayList.
     * @return
     */
    private ArrayList<Incident> cloneList(){
        ArrayList<Incident> newList = new ArrayList<>();
        for(Incident incident : incidents){
            newList.add(new Incident(incident));
        }
        return newList;
    }

    private void setupFakeData(){
        //Incident with no first responders.
        this.add(new Incident( "Test Title", "Test description", "Location",
                IncidentStatus.IN_PROGRESS, IncidentType.FIRE,IncidentPriority.HIGH));

        //Incident with first responders.
        Incident test = new Incident("Test 2", "Test Incident with first responders","Location", IncidentStatus.IN_PROGRESS
                ,IncidentType.EMT, IncidentPriority.HIGH);
        test.addAssignedResponder(4);
        this.add(test);
    }

}
