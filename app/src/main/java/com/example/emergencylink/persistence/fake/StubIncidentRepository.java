package com.example.emergencylink.persistence.fake;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.persistence.interfaces.IncidentRepository;
import com.example.emergencylink.objects.Incident;
import java.util.ArrayList;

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
