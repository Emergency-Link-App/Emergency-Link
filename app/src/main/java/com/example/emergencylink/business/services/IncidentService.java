package com.example.emergencylink.business.services;
import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.business.validators.IncidentValidator;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.data.interfaces.IncidentRepository;
import java.util.ArrayList;
import java.util.List;
public class IncidentService {
    private final IncidentRepository incidentRepo;
    private final IncidentValidator incidentValidator;
    public IncidentService(IncidentRepository incidentRepo){
        this.incidentRepo = incidentRepo;
        this.incidentValidator = new IncidentValidator();
    }

    /**
     * Returns an incident based on the provided id.
     * @param
     * @return
     */
    public Incident getById(int id){
        if(id <1){throw new IllegalArgumentException("Invalid id, must be greater than 0");}
        Incident result =  incidentRepo.getById(id);
        if(result == null){throw new IllegalArgumentException("Incident with ID: " + id +" does not exist");}

        return result;
    }

    public ArrayList<Incident> getAll(){
        return incidentRepo.getAll();
    }

    public Incident add(Incident incident){
        if(incident == null) {throw new IllegalArgumentException("Incident is required");}
        if(incident.getId()!=0){throw new IllegalArgumentException("Incident already has ID, use update");}

        List<String> errors = incidentValidator.validate(incident);
        if(!errors.isEmpty()) {
            throw new InvalidIncidentException(errors);
        }
        return incidentRepo.add(incident);
    }

    public void delete(int id){
        if(id<1){throw new IllegalArgumentException("Incident ID must be greater than 0");}
        if(incidentRepo.getById(id)==null){ throw new IllegalArgumentException("Incident with ID "+ id +" does not exist");}
        incidentRepo.deleteById(id);
    }
}
