package com.example.emergencylink.persistence.fake;

import com.example.emergencylink.business.validators.HistoryValidator;
import com.example.emergencylink.objects.HistoryItem;
import com.example.emergencylink.persistence.interfaces.HistoryRepo;

import java.util.ArrayList;
import java.util.stream.Collectors;

public class StubHistoryRepo implements HistoryRepo {
    private final ArrayList<HistoryItem> items;


    public StubHistoryRepo(){
        this.items = new ArrayList<>();
    }
    public void add(HistoryItem historyItem){
        if(historyItem ==null){
            throw new IllegalArgumentException("HistoryItem may not be null");
        }
        items.add(historyItem);
    }
    @Override
    public ArrayList<HistoryItem> getAllByIncidentId(int id){

        //Get all items by the incident ID then convert them into new HistoryItems so history can't be changed.
        return (ArrayList<HistoryItem>)items.stream()
                .filter(e->e.getIncidentId()==id)
                .map(HistoryItem::new)
                .collect(Collectors.toList());
    }
}
