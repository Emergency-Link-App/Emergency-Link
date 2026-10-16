package com.example.emergencylink.business.services;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.data.interfaces.IncidentRepository;
public class IncidentService {
    private final IncidentRepository incidentRepo;

    public IncidentService(IncidentRepository incidentRepo){
        this.incidentRepo = incidentRepo;
    }

    public Incident add(Incident incident){

        if(incident == null) {throw new IllegalArgumentException("Incident is required");}
        if(incident.getId()!=0){throw new IllegalArgumentException("Incident already has ID, use ");}
        if(incident.getLocation() == null || incident.getLocation().isEmpty()){ throw new IllegalArgumentException("Incident must have a location");}
        if(incident.getTitle() ==null ||incident.getTitle().isEmpty() ){throw new IllegalArgumentException("Incident must have a title");}
        if(incident.getType()==null){throw new IllegalArgumentException("Incident must have a type");}

        return incidentRepo.add(incident);
    }
}
