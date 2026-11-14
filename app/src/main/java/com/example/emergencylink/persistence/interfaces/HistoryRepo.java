package com.example.emergencylink.persistence.interfaces;

import com.example.emergencylink.objects.HistoryItem;

public interface HistoryRepo {
    public void add(HistoryItem historyItem);
}
