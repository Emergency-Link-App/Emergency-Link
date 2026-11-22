package com.example.emergencylink.business.services;

import com.example.emergencylink.business.util.Strings;
import com.example.emergencylink.business.validators.HistoryValidator;
import com.example.emergencylink.objects.ActionType;
import com.example.emergencylink.objects.HistoryItem;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.persistence.interfaces.HistoryRepo;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Records and reads the history of incidents: who created, edited or deleted an incident,
 * and what changed. It is currently specific to incidents; it can be made generic later if
 * other kinds of records need history.
 */
public class HistoryService{
    private final HistoryRepo repo;
    private final HistoryValidator validator;

    /**
     * Creates the service.
     * @param repo where history entries are stored
     */
    public HistoryService(HistoryRepo repo){
        this.repo = repo;
        validator = new HistoryValidator();
    }

    /**
     * Use to track creating a new incident.
     * The entry is stamped with the incident's created time and describes its id and title.
     * @param incident the incident that was created (needs its id and created time set)
     * @param sessionToken the logged-in user who created it
     * @throws RuntimeException if the history entry fails validation (thrown by the validator)
     */
    public void recordCreate(Incident incident, SessionToken sessionToken){
        HistoryItem item = new HistoryItem(ActionType.CREATE, sessionToken.getUserId(),
                incident.getId(), incident.getCreated(),"Created incident "+incident.getId()
                + ", title: " + incident.getTitle());
        validator.validateOrThrow(item);
        repo.add(item);
    }

    /**
     * Use to track deleting an incident. Call it with the incident as it was before it was removed.
     * @param incident the incident that was deleted
     * @param sessionToken the logged-in user who deleted it
     * @param time when the delete happened (the entry is stamped with this)
     * @throws RuntimeException if the history entry fails validation (thrown by the validator)
     */
    public void recordDelete(Incident incident, SessionToken sessionToken, Instant time){
        HistoryItem item = new HistoryItem(ActionType.DELETE, sessionToken.getUserId(),
                incident.getId(), time,"Deleted incident " + incident.getId()+
                " title:" + incident.getTitle());
        validator.validateOrThrow(item);
        repo.add(item);
    }

    /**
     * Use to track editing an incident. The entry lists every field that changed (description,
     * title, type, priority, status, location) as "From {old} To {new}", followed by each responder
     * that was added or removed. It is stamped with the edited incident's updated time.
     * @param edited the incident after the edit (needs its updated time set)
     * @param old the incident as it was before the edit
     * @param sessionToken the logged-in user who made the edit
     * @param addedResponders ids of responders added by the edit, or null if none
     * @param removedResponders ids of responders removed by the edit, or null if none
     * @throws RuntimeException if the history entry fails validation (thrown by the validator)
     */
    public void recordEdit(Incident edited, Incident old, SessionToken sessionToken,
                           ArrayList<Integer> addedResponders, ArrayList<Integer> removedResponders) {
        ArrayList<String> changes = new ArrayList<>();
        changes.add("Incident " + edited.getId() +" edited: ");
        if (!edited.getDescription().equals(old.getDescription())) {
            changes.add(String.format(Locale.ROOT, "Description changed: From {%s} To {%s}", old.getDescription(), edited.getDescription()));
        }
        if (!edited.getTitle().equals(old.getTitle())) {
            changes.add(String.format(Locale.ROOT, "Title changed: From {%s} To {%s}", old.getTitle(), edited.getTitle()));
        }
        if (!edited.getType().equals(old.getType())) {
            changes.add(String.format(Locale.ROOT, "Type changed: From {%s} To {%s}", old.getType().getDisplayValue(), edited.getType().getDisplayValue()));
        }
        if (!edited.getPriority().equals(old.getPriority())) {
            changes.add(String.format(Locale.ROOT, "Priority changed: From {%s} To {%s}", old.getPriority().getDisplayValue(), edited.getPriority().getDisplayValue()));
        }
        if (!edited.getStatus().equals(old.getStatus())) {
            changes.add(String.format(Locale.ROOT, "Status changed: From {%s} To {%s}", old.getStatus().getDisplayValue(), edited.getStatus().getDisplayValue()));
        }
        if (!edited.getLocation().equals(old.getLocation())) {
            changes.add(String.format(Locale.ROOT, "Location changed: From {%s} To {%s}", old.getLocation(), edited.getLocation()));
        }
        if (addedResponders != null && !addedResponders.isEmpty()) {
            for (int added : addedResponders) {
                changes.add(String.format(Locale.ROOT, "Responder added: {%d}", added));
            }
        }
        if (removedResponders != null && !removedResponders.isEmpty()) {
            for (int removed : removedResponders) {
                changes.add(String.format(Locale.ROOT, "Responder removed: {%d}", removed));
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

    /**
     * Returns the history entries recorded for one incident.
     * @param id id of the incident
     * @return the entries for that incident, as returned by the repository
     * @throws IllegalArgumentException if the id is less than 1
     */
    public ArrayList<HistoryItem> getAllByID(int id){
        if(id <= Incident.NEW_ID){
            throw new IllegalArgumentException("ID must be greater than 0");
        }

        return repo.getAllByIncidentId(id);
    }
}