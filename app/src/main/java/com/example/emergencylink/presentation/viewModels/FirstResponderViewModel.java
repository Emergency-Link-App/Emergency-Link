package com.example.emergencylink.presentation.viewModels;

import androidx.lifecycle.ViewModel;

import com.example.emergencylink.business.services.IncidentService;

public class FirstResponderViewModel extends ViewModel {

    private final IncidentService incidentService;

    public FirstResponderViewModel(IncidentService incidentService){
        this.incidentService = incidentService;
    }



}
