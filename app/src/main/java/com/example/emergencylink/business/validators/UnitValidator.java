package com.example.emergencylink.business.validators;

import com.example.emergencylink.business.util.Strings;
import com.example.emergencylink.objects.Unit;

import java.util.ArrayList;
import java.util.List;

public class UnitValidator {

    public List<String> validate(Unit unit){
        List<String> errors = new ArrayList<>();


        if(Strings.isBlank(unit.getUnitName())) errors.add("Name is Required");
        if(unit.getUnitType() == null) errors.add("Type is Required");
        if(unit.getAssignedResponders() == null){errors.add("assigned Responders are Required");}
        if(unit.getCallStatus() == null){errors.add("Unit call status must not be null");}
        return errors;
    }
}
