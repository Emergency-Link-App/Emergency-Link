package com.example.emergencylink.business.services;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.data.interfaces.IncidentRepository;
import java.util.Optional;
import java.util.ArrayList;
public class IncidentService {
    private final IncidentRepository incidentRepo;

    public IncidentService(IncidentRepository incidentRepo){
        this.incidentRepo = incidentRepo;
    }

    /**
     * Returns an incident based on the provided id.
     * @param id
     * @return
     */
    public Incident getById(int id){
        if(id <1){throw new IllegalArgumentException("Invalid id, must be greater than 0");}
        Incident result =  incidentRepo.getById(id);
        if(result == null){throw new IllegalArgumentException("Incident with ID:" + id +"exists");}

        return result;
    }

    public ArrayList<Incident> getAll(){
        return incidentRepo.getAll();
    }

    public Incident add(Incident incident){

        if(incident == null) {throw new IllegalArgumentException("Incident is required");}
        if(incident.getId()!=0){throw new IllegalArgumentException("Incident already has ID, use ");}
        if(incident.getLocation() == null || incident.getLocation().isEmpty()){ throw new IllegalArgumentException("Incident must have a location");}
        if(incident.getTitle() ==null ||incident.getTitle().isEmpty() ){throw new IllegalArgumentException("Incident must have a title");}
        if(incident.getType()==null){throw new IllegalArgumentException("Incident must have a type");}

        return incidentRepo.add(incident);
    }

    public void delete(int id){
        if(incidentRepo.getById(id) ==null){throw new IllegalArgumentException("Incident with id"
                + id +"does not exist"); }

        incidentRepo.deleteById(id);
    }
}
