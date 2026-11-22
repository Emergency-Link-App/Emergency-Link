package com.example.emergencylink.presentation.viewModels;

import com.example.emergencylink.objects.HistoryItem;

/**
 * class represent a history list item
 */
public class HistoryListItem {

    private final HistoryItem historyItem;
    private final String userName;

    public HistoryListItem(HistoryItem historyItem,String userName){
        this.historyItem = historyItem;
        this.userName = userName;
    }

    public HistoryItem getHistoryItem(){return historyItem;}
    public String getUserName(){return userName;}
}
