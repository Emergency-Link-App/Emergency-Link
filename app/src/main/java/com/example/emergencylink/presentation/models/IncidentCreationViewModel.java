package com.example.emergencylink.presentation.models;

import static androidx.lifecycle.SavedStateHandleSupport.createSavedStateHandle;
import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.business.services.IncidentService;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.User;

import java.util.List;

public class IncidentCreationViewModel extends ViewModel {

    private final UserService userService;
    public IncidentCreationViewModel(UserService userService){
        this.userService = userService;
    }

    public List<User> getFirstResponders(IncidentType type){
        return userService.getAvailableResponders(type);
    }

    static final ViewModelInitializer<IncidentCreationViewModel> initializer = new ViewModelInitializer<>(
            IncidentCreationViewModel.class,
            creationExtras -> {
                EmergencyLink app = (EmergencyLink) creationExtras.get(APPLICATION_KEY);
                assert app != null;
                SavedStateHandle savedStateHandle = createSavedStateHandle(creationExtras);

                return new IncidentCreationViewModel(app.getUserService());
            }
    );
}
