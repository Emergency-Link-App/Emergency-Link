package com.example.emergencylink.presentation.viewModels;

import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.business.services.IncidentService;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.SessionToken;

import java.util.List;

/**
 * View model for the first responder list activity fragment
 * helps with managing the list of assigned incidents
 */
public class FirstResponderListViewModel extends ViewModel {

    private final MutableLiveData<String> errorMsg = new MutableLiveData<>(null);
    private final MutableLiveData<List<Incident>> incidents = new MutableLiveData<>(null);
    private final IncidentService incidentService;
    private final SessionToken token;

    public FirstResponderListViewModel(IncidentService incidentService, SessionToken token){
        this.incidentService = incidentService;
        this.token = token;
    }

    /**
     * fetch the most recent incident assigned to a first responder
     * @return the latest incident assigned to a first responder or null if there are none assigned
     */
    public List<Incident> fetchLatestIncidents(int limit){

        int userId = token.getUserId();
        List<Incident> result = null;

        try{
            //fetch all incidents related to the user
            result = incidentService.findIncidentsByUserId(userId, limit);

            //reset error message
            errorMsg.setValue(null);

        }catch (IllegalArgumentException e) {

            //set the error message
            errorMsg.setValue(e.getMessage());
        }

        //trigger observer
        incidents.setValue(result);

        return result;
    }


    //view model initializer
    public static final ViewModelInitializer<FirstResponderListViewModel> initializer = new ViewModelInitializer<>( FirstResponderListViewModel.class

            // Getting the Application instance from creation extras.
            , creationExtras -> {
                EmergencyLink app = (EmergencyLink) creationExtras.get(APPLICATION_KEY);

                if (app == null) {
                    throw new IllegalStateException("Application is not available");
                }

                return new FirstResponderListViewModel(app.getIncidentService(), app.getSessionToken());
            }
    );

    //getter
    public LiveData<String> getErrorMsg() {return this.errorMsg;}
    public LiveData<List<Incident>> getIncidents() {return this.incidents;}
}
