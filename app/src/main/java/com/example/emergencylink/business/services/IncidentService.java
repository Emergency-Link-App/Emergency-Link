package com.example.emergencylink.business.services;
import com.example.emergencylink.Exceptions.IncidentDoesNotExistException;
import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.business.validators.IncidentValidator;
import com.example.emergencylink.Exceptions.InvalidIncidentPriority;
import com.example.emergencylink.Exceptions.InvalidIncidentStatus;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.data.interfaces.IncidentRepository;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;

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
     * @param id - Unique identifier for incidents
     * @return Incident - the found incident
     */
    public Incident getById(int id){
        checkNegID(id);
        Incident result =  incidentRepo.getById(id);
        if(result == null){throw new IncidentDoesNotExistException(id);}
        return result;
    }

    /**
     * Returns all the incidents in the current list
     * @return Incident - all the available incidents
     */
    public ArrayList<Incident> getAll(){
        return incidentRepo.getAll();
    }


    /**
     * Takes an incident and adds it to the list
     * @param incident - the incident that needs to be added
     * @return Incident - the added incident
     */

    public Incident add(Incident incident){
        if(incident == null) {throw new IllegalArgumentException("Incident is required");}
        if(incident.getId()!=0){throw new IllegalArgumentException("Incident already has ID, use update");}

        List<String> errors = incidentValidator.validate(incident);
        if(!errors.isEmpty()) {
            throw new InvalidIncidentException(errors);
        }
        return incidentRepo.add(incident);
    }

    /**
     * Updates the Incident, if exists, by the new given status
     * @param id for the current incident
     * @param status the new status
     */
    public void updateStatus(int id, IncidentStatus status){
        //input check
        if(status == null){throw new InvalidIncidentStatus();}
        checkNegID(id);
        checkIncidentExists(id);

        incidentRepo.updateStatus(id,status);
    }

    /**
     * Updates the Incident, if exists, by the new given priority
     * @param id for the current incident
     * @param priority the new priority
     */
    public void updatePriority(int id, IncidentPriority priority){
        //input check
        if(priority == null){throw new InvalidIncidentPriority();}
        checkNegID(id);
        checkIncidentExists(id);

        incidentRepo.updatePriority(id,priority);
    }


    /**
     * Deletes an existing incident with the id given.
     * @param id - Unique identifier for incidents
     */
    public void delete(int id){
        checkNegID(id);
        checkIncidentExists(id);
        incidentRepo.deleteById(id);
    }

    //===============================================
    //HELPERS
    //===============================================

    //To avoid dry
    private void checkIncidentExists(int id){
        if(incidentRepo.getById(id)==null){throw new IncidentDoesNotExistException(id);}
    }

    //To avoid dry
    private void checkNegID(int id){
        if(id<1){throw new InvalidIdException();}
    }
}
