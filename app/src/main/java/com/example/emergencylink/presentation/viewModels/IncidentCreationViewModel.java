package com.example.emergencylink.presentation.viewModels;

import static androidx.lifecycle.SavedStateHandleSupport.createSavedStateHandle;
import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.User;

import com.example.emergencylink.business.services.IncidentService;
import com.example.emergencylink.objects.Incident;

import java.util.List;

public class IncidentCreationViewModel extends ViewModel {

    private final UserService userService;
    private final IncidentService incidentService;
    public IncidentCreationViewModel(UserService userService, IncidentService incidentService){
        this.userService = userService;
        this.incidentService = incidentService;
    }

    public List<User> getFirstResponders(IncidentType type){
        return userService.getAvailableResponders(type);
    }

    public static final ViewModelInitializer<IncidentCreationViewModel> initializer = new ViewModelInitializer<>(
            IncidentCreationViewModel.class,
            creationExtras -> {
                EmergencyLink app = (EmergencyLink) creationExtras.get(APPLICATION_KEY);
                assert app != null;
                SavedStateHandle savedStateHandle = createSavedStateHandle(creationExtras);

                return new IncidentCreationViewModel(app.getUserService(), app.getIncidentService());
            }
    );

    public Incident createIncident(
            String title,
            String location,
            String description,
            IncidentStatus status,
            IncidentType type,
            IncidentPriority priority) {

        // Construct the incident.
        Incident incident = new Incident(
                0,
                title,
                description,
                location,
                status,
                type,
                priority
        );

        // Save the incident through the business layer.
        return incidentService.add(incident);
    }
}
