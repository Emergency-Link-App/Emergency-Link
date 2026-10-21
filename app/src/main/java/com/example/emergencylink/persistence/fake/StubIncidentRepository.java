package com.example.emergencylink.persistence.fake;
import com.example.emergencylink.persistence.interfaces.IncidentRepository;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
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
    }

    @Override
    public Incident add(Incident incident){
        this.incidents.add(incident);
        incident.setId(++lastId);
        return incident;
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
     * Find
     */
    @Override
    public List<Incident> find(IncidentQuery query){
        Predicate<Incident> p = incident -> true;
        if(query.getId() != null){
            p = p.and(incident -> query.getId() == incident.getId());
        }
        if(query.getDescription() != null){
            p = p.and(incident -> query.getDescription().equals(incident.getDescription()));
        }
        if(query.getLocation()!=null){
            p = p.and(incident -> query.getLocation().equals(incident.getLocation()));
        }
        if(query.getPriority()!=null){
            p=p.and(incident -> query.getPriority().equals(incident.getPriority()));
        }
        if(query.getStatus()!=null){
            p=p.and(incident -> query.getStatus().equals(incident.getStatus()));
        }
        if(query.getTitle()!=null){
            p=p.and(incident->query.getTitle().equals(incident.getTitle()));
        }

        Stream<Incident> result = incidents.stream().filter(p);
        if(query.getLimit() !=null){
            result = result.limit(query.getLimit());
        }
        return result.collect(Collectors.toList());

    }

    /**
     * returns an interable object of lists.
     */
    @Override
    public ArrayList<Incident> getAll() {
        return cloneList();
    }

    @Override
    public void deleteById(int id) {
        incidents.removeIf(incident -> incident.getId() == id);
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


}
