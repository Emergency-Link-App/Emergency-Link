package com.example.emergencylink.presentation.viewModels;

import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.business.services.IncidentService;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.SessionToken;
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
    private final SessionToken token;

    public FirstResponderViewModel(IncidentService incidentService, SessionToken token){
        this.incidentService = incidentService;
        this.token = token;
    }

    //view model initializer
    public static final ViewModelInitializer<FirstResponderViewModel> initializer = new ViewModelInitializer<>( FirstResponderViewModel.class

            // Getting the Application instance from creation extras.
            , creationExtras -> {
                EmergencyLink app = (EmergencyLink) creationExtras.get(APPLICATION_KEY);

                if (app == null) {
                    throw new IllegalStateException("Application is not available");
                }

                return new FirstResponderViewModel(app.getIncidentService(), app.getSessionToken());
            }
    );

    //getters
    public LiveData<String> getTitle() {return this.titleDisplay;}

    public LiveData<String> getType() {return this.type;}

    public LiveData<String> getLocation() {return this.location;}

    public LiveData<CallStatus> getStatus() {return this.status;}

    public LiveData<IncidentPriority> getPriority() {return this.priority;}

    public LiveData<List<User>> getAssignedTo() {return this.assignedTo;}

    public LiveData<String> getDescription() {return this.description;}
}
