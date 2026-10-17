package com.example.emergencylink.data.fake;
import com.example.emergencylink.data.interfaces.IncidentRepository;
import com.example.emergencylink.objects.Incident;
import java.util.*;
import java.util.ArrayList;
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
                return incident;
            }
        }
        return null;
    }

    /**
     * returns an interable object of lists.
     * @return
     */
    @Override
    public ArrayList<Incident> getAll() {
        return cloneList();
    }

    @Override
    public void deleteById(int id) {
        for(Incident incident : incidents){
            if(incident.getId()==id){
                incidents.remove(incident);
            }
        }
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
