package com.example.emergencylink.persistence.fake;

import com.example.emergencylink.business.validators.HistoryValidator;
import com.example.emergencylink.objects.HistoryItem;
import com.example.emergencylink.persistence.interfaces.HistoryRepo;

import java.util.ArrayList;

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
}
