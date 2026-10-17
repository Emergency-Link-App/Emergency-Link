package com.example.emergencylink.data.fake;
import com.example.emergencylink.data.interfaces.IncidentRepository;
import com.example.emergencylink.objects.Incident;
import java.util.*;
public class StubIncidentRepository implements IncidentRepository {
    private final ArrayList<Incident> incidents;
    private int lastId;
    public StubIncidentRepository(){
        this.incidents = new ArrayList<Incident>();
        this.lastId = 0;
    }


    @Override
    public Incident add(Incident incident) throws IllegalArgumentException {
        this.incidents.add(incident);
        incident.setId(++lastId);
        return incident;
    }


    @Override
   public Optional<Incident> getById(int id) {
        for(Incident incident : incidents){
            if(incident.getId()==id) {
                return Optional.of(incident);
            }
        }
        return Optional.empty();
    }
}
