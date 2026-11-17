package com.example.emergencylink.business.validators;

import com.example.emergencylink.Exceptions.InvalidHistoryException;
import com.example.emergencylink.business.util.Strings;
import com.example.emergencylink.objects.HistoryItem;

import java.util.ArrayList;
import java.util.List;

public class HistoryValidator extends Validator<HistoryItem> {

    public HistoryValidator() { super(InvalidHistoryException::new);}

    @Override
    public List<String> validate(HistoryItem historyItem){
        if(historyItem == null){
            throw new IllegalArgumentException("HistoryItem must not be null");
        }
        List<String> errors = new ArrayList<>();

        if(historyItem.getType()==null){errors.add("ActionType must not be null");}
        if(historyItem.getUserId()<1){errors.add("Invalid userId provided it must be greater than 0");}
        if(Strings.isBlank(historyItem.getDescription())){errors.add("Description must not be blank");}
        if(historyItem.getDateTime()==null){errors.add("DateTime must not be null");}
        if(historyItem.getIncidentId()<1){errors.add("Invalid incidentId provided it must be greater than 0");}

        return errors;
    }
}
