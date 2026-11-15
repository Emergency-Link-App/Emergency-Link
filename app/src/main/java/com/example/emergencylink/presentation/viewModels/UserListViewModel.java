package com.example.emergencylink.presentation.viewModels;

import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;

import java.util.ArrayList;
import java.util.List;

// ViewModel that provides the list of users to the UI.
public class UserListViewModel extends ViewModel {

    private final UserService userService;

    // Current filters. null means "All" (no filtering on that field).
    private UserType userTypeFilter = null;
    private CallStatus statusFilter = null;
    private IncidentType incidentTypeFilter = null;
    private final MutableLiveData<List<User>> users =
            new MutableLiveData<>(new ArrayList<>());

    public UserListViewModel(UserService userService) {
        this.userService = userService;
    }

    public LiveData<List<User>> getUsers() {
        return users;
    }
    public UserType getUserTypeFilter() { return userTypeFilter; }
    public CallStatus getStatusFilter() { return statusFilter; }
    public IncidentType getIncidentTypeFilter() { return incidentTypeFilter; }
    public void setUserTypeFilter(UserType userType) {
        if (this.userTypeFilter == userType) return;   // nothing changed
        this.userTypeFilter = userType;
        loadUsers();
    }

    public void setStatusFilter(CallStatus status) {
        if (this.statusFilter == status) return;
        this.statusFilter = status;
        loadUsers();
    }

    public void setIncidentTypeFilter(IncidentType incidentType) {
        if (this.incidentTypeFilter == incidentType) return;
        this.incidentTypeFilter = incidentType;
        loadUsers();
    }
    // Loads the users that match the current filters.
    public void loadUsers() {
        users.setValue(userService.findUsers(
                userTypeFilter, statusFilter, incidentTypeFilter));
    }

    // Defines how Android creates the ViewModel.
    public static final ViewModelInitializer<UserListViewModel>
            initializer = new ViewModelInitializer<>(
            UserListViewModel.class,
            creationExtras -> {
                EmergencyLink app =
                        (EmergencyLink) creationExtras.get(APPLICATION_KEY);

                if (app == null) {
                    throw new IllegalStateException(
                            "Application is not available");
                }

                return new UserListViewModel(app.getUserService());
            }
    );
}