package com.example.emergencylink.business.services;

import com.example.emergencylink.business.validators.HistoryValidator;
import com.example.emergencylink.objects.ActionType;
import com.example.emergencylink.objects.HistoryItem;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.persistence.interfaces.HistoryRepo;

/**
 * This class is used to track history of incidents. Was going to make this generic but will refactor later if needed.
 *
 */
public class HistoryService{
    private final HistoryRepo repo;
    private final HistoryValidator validator;
    public HistoryService(HistoryRepo repo){
        this.repo = repo;
        validator = new HistoryValidator();
    }

    /**
     * Use to track creating a new incident.
     * @param incident
     * @param sessionToken
     */
    public void recordCreate(Incident incident, SessionToken sessionToken){
        HistoryItem item = new HistoryItem(ActionType.CREATE, sessionToken.getUserId(),
                incident.getId(), incident.getCreated(),"Created incident "+incident.getId());
        validator.validateOrThrow(item);
        repo.add(item);
    }

}
