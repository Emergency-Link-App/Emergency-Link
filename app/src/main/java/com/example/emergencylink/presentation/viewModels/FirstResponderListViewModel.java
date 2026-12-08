package com.example.emergencylink.presentation.viewModels;

import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.business.services.DispatchService;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.SessionToken;

import java.util.List;
import java.util.function.Supplier;

/**
 * View model for the first responder list activity fragment
 * helps with managing the list of assigned incidents
 */
public class FirstResponderListViewModel extends ViewModel {

    private final MutableLiveData<String> errorMsg = new MutableLiveData<>(null);
    private final MutableLiveData<List<Incident>> incidents = new MutableLiveData<>(null);
    private final DispatchService dispatchService;
    private final Supplier<SessionToken> token;

    public FirstResponderListViewModel(DispatchService dispatchService, Supplier<SessionToken> token){
        this.dispatchService = dispatchService;
        this.token = token;
    }

    /**
     * Fetches the incidents assigned to the unit the logged-in first responder belongs to.
     * @param limit the maximum number of incidents to return
     * @return the incidents (empty if the responder is not in a unit or the unit has none),
     *         or null if the lookup failed (see {@link #getErrorMsg()})
     */
    public List<Incident> fetchLatestIncidents(int limit){
        int userId = token.get().getUserId();

        List<Incident> result = null;

        try{
            // incidents held by the responder's unit
            result = dispatchService.findIncidentsByResponder(userId, limit);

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

        return new FirstResponderListViewModel(app.getDispatchService(), app::getSessionToken);
    }
    );

    //getter
    public LiveData<String> getErrorMsg() {return this.errorMsg;}
    public LiveData<List<Incident>> getIncidents() {return this.incidents;}
}
