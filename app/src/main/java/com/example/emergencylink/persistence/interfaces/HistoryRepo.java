package com.example.emergencylink.persistence.interfaces;

import com.example.emergencylink.objects.HistoryItem;

import java.util.ArrayList;

public interface HistoryRepo {
    public void add(HistoryItem historyItem);
    public ArrayList<HistoryItem> getAllByIncidentId(int incidentId);
}
