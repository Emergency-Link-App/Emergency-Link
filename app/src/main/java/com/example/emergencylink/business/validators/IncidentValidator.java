package com.example.emergencylink.business.validators;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.Exceptions.ValidationException;
import com.example.emergencylink.business.util.Strings;
import com.example.emergencylink.objects.Incident;
public class IncidentValidator extends Validator<Incident>{
    public IncidentValidator(){
        super(InvalidIncidentException::new);
    }
    @Override
    public List<String> validate(Incident incident) {
        List<String> errors = new ArrayList<>();

        if(Strings.isBlank(incident.getTitle())) errors.add("Title is Required");
        if(Strings.isBlank(incident.getLocation())) errors.add("Location is Required");
        if(incident.getType() == null) errors.add("Type is Required");
        if(incident.getStatus() == null) errors.add("Status is Required");
        if(incident.getPriority() == null) errors.add("Priority Level is Required");
        if(incident.getDescription() == null) errors.add("Description cannot be null.");
        if(incident.getAssignedResponders() == null){errors.add("assigned Responders are Required");}

        return errors;
    }
}