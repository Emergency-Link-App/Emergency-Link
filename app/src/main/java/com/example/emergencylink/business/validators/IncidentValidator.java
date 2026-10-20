package com.example.emergencylink.business.validators;
import java.util.ArrayList;
import java.util.List;
import com.example.emergencylink.objects.Incident;
public class IncidentValidator {

    public List<String> validate(Incident incident){
        List<String> errors = new ArrayList<>();

        if(isBlank(incident.getTitle())) errors.add("Title is Required");
        if(isBlank(incident.getLocation())) errors.add("Location is Required");
        if(incident.getType() == null) errors.add("Type is Required");
        if(incident.getDescription() == null) errors.add("Description is Required");
        if(incident.getStatus() == null) errors.add("Status is Required");
        if(incident.getPriority() == null) errors.add("Priority Level is Required");
        if(incident.getStatus() == null) errors.add("Status is Required.");
        if(incident.getDescription() == null) errors.add("Description cannot be null.");
        if(incident.getAssignedResponders() == null){errors.add("assigned Responders are Required");}

        return errors;
    }
    private boolean isBlank(String s){
        return s == null || s.trim().isEmpty();
    }
}
