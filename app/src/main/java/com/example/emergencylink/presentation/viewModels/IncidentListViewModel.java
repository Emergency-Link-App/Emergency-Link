package com.example.emergencylink.presentation.viewModels;

import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.business.services.IncidentService;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;

import java.util.List;

// ViewModel that provides incident data to the UI.
public class IncidentListViewModel extends ViewModel {

    // Service used to retrieve incident data.
    private final IncidentService incidentService;
    private final MutableLiveData<List<IncidentListItem>> incidents = new MutableLiveData<>(new ArrayList<>());
    private final UserService userService;

    // Receive the IncidentService when creating the ViewModel.
    public IncidentListViewModel(IncidentService incidentService, UserService userService) {
        this.incidentService = incidentService;
        this.userService =userService;
    }

    //TODO why is this here? (ill keep it here until this code is used)
    public UserService getUserService(){
        return this.userService;
    }
    // Retrieve all incidents from the service.
    public LiveData<List<IncidentListItem>> getIncidents() {
        return incidents;
    }
    public void loadIncidents() {
        List<Incident> allIncidents = incidentService.getAll();
        List<IncidentListItem> items = new ArrayList<>();

        for (Incident incident : allIncidents) {
            String responderNames = getResponderNames(incident);
            items.add(new IncidentListItem(incident, responderNames));
        }

        incidents.setValue(items);
    }

    private String getResponderNames(Incident incident) {
        List<Integer> responderIds = incident.getAssignedResponders();

        if (responderIds.isEmpty()) {
            return "Assigned responders: Unassigned";
        }

        StringBuilder names = new StringBuilder("Assigned responders: ");

        for (Integer responderId : responderIds) {
            User user = userService.getById(responderId);

            if (user != null && user.getUserType() == UserType.FirstResponder) {
                if (names.length() > "Assigned responders: ".length()) {
                    names.append(", ");
                }

                names.append(user.getFullName());
            }
        }

        if (names.length() == "Assigned responders: ".length()) {
            names.append("No responder details available");
        }

        return names.toString();
    }


    // Defines how Android creates the ViewModel.
    public static final ViewModelInitializer<IncidentListViewModel>
            initializer = new ViewModelInitializer<>(
            IncidentListViewModel.class,

            // Getting the Application instance from creation extras.
            creationExtras -> {
                EmergencyLink app =
                        (EmergencyLink) creationExtras.get(APPLICATION_KEY);

                if (app == null) {
                    throw new IllegalStateException(
                            "Application is not available");
                }

                return new IncidentListViewModel(
                        app.getIncidentService(), app.getUserService());
            }
    );
}