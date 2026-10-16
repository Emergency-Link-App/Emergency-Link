package com.example.emergencylink.data.fake;
import com.example.emergencylink.data.interfaces.IncidentRepository;
import com.example.emergencylink.objects.Incident;
import java.util.*;
public class StubIncidentRepository implements IncidentRepository {
    private final ArrayList<Incident> incidents;
    public StubIncidentRepository(){
        this.incidents = new ArrayList<Incident>();
    }

    @Override
    public Incident add(Incident incident){
        this.incidents.add(incident);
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
