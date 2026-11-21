package com.example.emergencylink.business.services;

import android.annotation.SuppressLint;

import com.example.emergencylink.business.util.Strings;
import com.example.emergencylink.business.validators.HistoryValidator;
import com.example.emergencylink.objects.ActionType;
import com.example.emergencylink.objects.HistoryItem;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.persistence.interfaces.HistoryRepo;

import java.time.Instant;
import java.util.ArrayList;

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
                incident.getId(), incident.getCreated(),"Created incident "+incident.getId()
                + ", title: " + incident.getTitle());
        validator.validateOrThrow(item);
        repo.add(item);
    }

    public void recordDelete(Incident incident, SessionToken sessionToken, Instant time){
        HistoryItem item = new HistoryItem(ActionType.DELETE, sessionToken.getUserId(),
                incident.getId(), time,"Deleted incident " + incident.getId()+
                " title:" + incident.getTitle());
        validator.validateOrThrow(item);
        repo.add(item);
    }

    @SuppressLint("DefaultLocale")
    public void recordEdit(Incident edited, Incident old, SessionToken sessionToken,
                           ArrayList<Integer> addedResponders, ArrayList<Integer> removedResponders) {
        ArrayList<String> changes = new ArrayList<>();
        changes.add("Incident " + edited.getId() +" edited: ");
        if (!edited.getDescription().equals(old.getDescription())) {
            changes.add(String.format("Description changed: From {%s} To {%s}", old.getDescription(), edited.getDescription()));
        }
        if (!edited.getTitle().equals(old.getTitle())) {
            changes.add(String.format("Title changed: From {%s} To {%s}", old.getTitle(), edited.getTitle()));
        }
        if (!edited.getType().equals(old.getType())) {
            changes.add(String.format("Type changed: From {%s} To {%s}", old.getType().getDisplayValue(), edited.getType().getDisplayValue()));
        }
        if (!edited.getPriority().equals(old.getPriority())) {
            changes.add(String.format("Priority changed: From {%s} To {%s}", old.getPriority().getDisplayValue(), edited.getPriority().getDisplayValue()));
        }
        if (!edited.getStatus().equals(old.getStatus())) {
            changes.add(String.format("Status changed: From {%s} To {%s}", old.getStatus().getDisplayValue(), edited.getStatus().getDisplayValue()));
        }
        if (!edited.getLocation().equals(old.getLocation())) {
            changes.add(String.format("Location changed: From {%s} To {%s}", old.getLocation(), edited.getLocation()));
        }
        if (addedResponders != null && !addedResponders.isEmpty()) {
            for (int added : addedResponders) {
                changes.add(String.format("Responder added: {%d}", added));
            }
        }
        if (removedResponders != null && !removedResponders.isEmpty()) {
            for (int removed : removedResponders) {
                changes.add(String.format("Responder removed: {%d}", removed));
            }
        }
        String description = String.join(";\n", changes);

        //Check that anything actually changed. If it did add to the repo.
        if (!Strings.isBlank(description)) {
            HistoryItem item = new HistoryItem(ActionType.EDIT, sessionToken.getUserId(),
                    edited.getId(), edited.getUpdated(), description);
            validator.validateOrThrow(item);
            repo.add(item);
        }
    }

    public ArrayList<HistoryItem> getAllByID(int id){
        if(id<1){
            throw new IllegalArgumentException("ID must be greater than 0");
        }

        return repo.getAllByIncidentId(id);
    }
}
