package com.example.emergencylink.presentation.viewModels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.emergencylink.business.services.IncidentService;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.User;

import java.util.List;

public class FirstResponderViewModel extends ViewModel {

    private final MutableLiveData<String> titleDisplay = new MutableLiveData<>("");
    private final MutableLiveData<String> type = new MutableLiveData<>("");
    private final MutableLiveData<String> location = new MutableLiveData<>("");
    private final MutableLiveData<CallStatus> status = new MutableLiveData<>(null);
    private final MutableLiveData<IncidentPriority> priority = new MutableLiveData<>(null);
    private final MutableLiveData<List<User>> assignedTo = new MutableLiveData<>(null);
    private final MutableLiveData<String> description = new MutableLiveData<>("");

    private final IncidentService incidentService;

    public FirstResponderViewModel(IncidentService incidentService){
        this.incidentService = incidentService;
    }

    //getters
    public LiveData<String> getTitle() {return this.titleDisplay;}

    public LiveData<String> getType() {return this.type;}

    public LiveData<String> getLocation() {return this.location;}

    public LiveData<CallStatus> getStatus() {return this.status;}

    public LiveData<IncidentPriority> getPriority() {return this.priority;}

    public LiveData<List<User>> getAssignedTo() {return this.assignedTo;}

    public LiveData<String> getDescription() {return this.description;}
}
