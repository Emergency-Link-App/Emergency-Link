package com.example.emergencylink.data;
import com.example.emergencylink.objects.Incident;
import java.util.*;
public class IncidentStubRepository implements IncidentRepository{
    private final ArrayList<Incident> incidents;
    public IncidentStubRepository(){
        this.incidents = new ArrayList<Incident>();
    }
    public void add(Incident incident){
        this.incidents.add(incident);
    }
    public void addAll(List<Incident> incdients){
        this.incidents.addAll(incidents);
    }
}
