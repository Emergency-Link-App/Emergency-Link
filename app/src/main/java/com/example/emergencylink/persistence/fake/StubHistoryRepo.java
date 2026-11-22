package com.example.emergencylink.persistence.fake;

import com.example.emergencylink.business.validators.HistoryValidator;
import com.example.emergencylink.objects.HistoryItem;
import com.example.emergencylink.persistence.interfaces.HistoryRepo;

import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 * Stub implementation of HistoryRepo.
 * Stores incident history items in memory for testing and development.
 */
public class StubHistoryRepo implements HistoryRepo {
    private final ArrayList<HistoryItem> items;


    /**
     * Initializes an empty list of history items.
     */
    public StubHistoryRepo(){
        this.items = new ArrayList<>();
    }

    /**
     * Adds a history item to the repository.
     *
     * @param historyItem the history item to add
     * @throws IllegalArgumentException if the history item is null
     */
    public void add(HistoryItem historyItem){
        if(historyItem ==null){
            throw new IllegalArgumentException("HistoryItem may not be null");
        }
        items.add(historyItem);
    }

    /**
     * Retrieves all history items associated with an incident.
     * Returns copies so changes to the returned items do not affect the stored history.
     *
     * @param id the ID of the incident
     * @return an ArrayList containing copies of the matching history items
     */
    @Override
    public ArrayList<HistoryItem> getAllByIncidentId(int id){

        // Get all items by the incident ID, then convert them into new HistoryItems so stored history cannot be changed.
        return (ArrayList<HistoryItem>)items.stream()
                .filter(e->e.getIncidentId()==id)
                .map(HistoryItem::new)
                .collect(Collectors.toList());
    }
}