package com.example.emergencylink.presentation.viewModels;

import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.business.services.IncidentService;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.SessionToken;

import java.time.Instant;
import java.util.List;

public class FirstResponderPrevViewModel extends ViewModel {

    private final MutableLiveData<String> title = new MutableLiveData<>(null);
    private final MutableLiveData<IncidentType> type = new MutableLiveData<>(null);
    private final MutableLiveData<String> location = new MutableLiveData<>(null);
    private final MutableLiveData<IncidentStatus> status = new MutableLiveData<>(null);
    private final MutableLiveData<IncidentPriority> priority = new MutableLiveData<>(null);
    private final MutableLiveData<List<Integer>> assignedTo = new MutableLiveData<>(null);
    private final MutableLiveData<String> description = new MutableLiveData<>(null);
    private final MutableLiveData<Instant> created = new MutableLiveData<>(null);
    private final MutableLiveData<Instant> updated = new MutableLiveData<>(null);
    private final MutableLiveData<String> errorMsg = new MutableLiveData<>(null);

    private final IncidentService incidentService;
    private final SessionToken token;

    public FirstResponderPrevViewModel(IncidentService incidentService, SessionToken token){
        this.incidentService = incidentService;
        this.token = token;
    }

    /**
     * fetch the most recent incident assigned to a first responder
     * @return the latest incident assigned to a first responder or null if there are none assigned
     */
    public Incident fetchLatestIncident(){

        int userId = token.getUserId();
        Incident incident = null;

        try{
            //fetch all incidents related to the user
            List<Incident> incidents = incidentService.findIncidentsByUserId(userId, 1);

            //return the first found or null
            if(!incidents.isEmpty()) incident = incidents.get(0);

            //reset error message
            errorMsg.setValue(null);

        }catch (IllegalArgumentException e) {

            //set the error message
            errorMsg.setValue(e.getMessage());
        }

        return incident;
    }

    /**
     * Feed latest incident data to page observers
     * @param incident most recent incident to be displayed
     */
    public void inflateData(Incident incident){

        if (incident != null){
            title.setValue(incident.getTitle());
            type.setValue(incident.getType());
            location.setValue(incident.getLocation());
            status.setValue(incident.getStatus());
            priority.setValue(incident.getPriority());
            assignedTo.setValue(incident.getAssignedResponders());
            description.setValue(incident.getDescription());
            created.setValue(incident.getCreated());
            updated.setValue(incident.getUpdated());
        }
    }

    //view model initializer
    public static final ViewModelInitializer<FirstResponderPrevViewModel> initializer = new ViewModelInitializer<>( FirstResponderPrevViewModel.class

            // Getting the Application instance from creation extras.
            , creationExtras -> {
                EmergencyLink app = (EmergencyLink) creationExtras.get(APPLICATION_KEY);

                if (app == null) {
                    throw new IllegalStateException("Application is not available");
                }

                return new FirstResponderPrevViewModel(app.getIncidentService(), app.getSessionToken());
            }
    );

    //getters
    public LiveData<String> getTitle() {return this.title;}

    public LiveData<IncidentType> getType() {return this.type;}

    public LiveData<String> getLocation() {return this.location;}

    public LiveData<IncidentStatus> getStatus() {return this.status;}

    public LiveData<IncidentPriority> getPriority() {return this.priority;}

    public LiveData<String> getDescription() {return this.description;}

    public LiveData<Instant> getCreated() {return this.created;}

    public LiveData<Instant> getUpdated() {return this.updated;}
}
