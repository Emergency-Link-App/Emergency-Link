package com.example.emergencylink.presentation.viewModels;

import static androidx.lifecycle.SavedStateHandleSupport.createSavedStateHandle;
import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.Exceptions.FirstResponderUnavailableException;
import com.example.emergencylink.Exceptions.IncidentDoesNotExistException;
import com.example.emergencylink.Exceptions.InvalidCredentialException;
import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.Exceptions.InvalidLoginException;
import com.example.emergencylink.Exceptions.UserTypeMismatchException;
import com.example.emergencylink.business.services.AddressService;
import com.example.emergencylink.business.services.DispatchService;
import com.example.emergencylink.business.services.LoginService;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.objects.User;

import com.example.emergencylink.business.services.IncidentService;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.UserType;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * View model for the incident creation activity
 */
public class IncidentCreationViewModel extends ViewModel {

    private final UserService userService;
    private final IncidentService incidentService;
    private final DispatchService dispatchService;
    private final LoginService loginService;
    private final AddressService addressService;
    private final Supplier<SessionToken> onTokenIssued;
    public IncidentCreationViewModel(UserService userService, IncidentService incidentService,
                                     DispatchService dispatchService, LoginService loginService,
                                     Supplier<SessionToken> onTokenIssued,
                                     AddressService addressService){
        this.userService = userService;
        this.incidentService = incidentService;
        this.dispatchService = dispatchService;
        this.loginService = loginService;
        this.onTokenIssued = onTokenIssued;
        this.addressService = addressService;
    }

    public Incident getIncidentById(int incidentId) {
        return incidentService.getById(incidentId);
    }

    public List<User> getFirstResponders(IncidentType type, Incident incident) {
        // Getting available first responders
        List<User> users = new ArrayList<>(userService.findUsers(UserType.FirstResponder, CallStatus.Available, type));

        // When editing with the incident's original type, keep its current responder(s) selectable.
        if (incident != null && incident.getType() == type) {
            for (Integer assignedId : incident.getAssignedResponders()) {
                User assigned = userService.getById(assignedId);

                // Only first responders belong in this list, and avoid adding duplicates.
                // Since firstResponder.java got removed had to  change it to use the current implementation
                if (assigned != null
                        && assigned.getUserType() == UserType.FirstResponder
                        && !containsUser(users, assigned.getId())) {
                    users.add(0, assigned);
                }
            }
        }
        return users;
    }

    private boolean containsUser(List<User> users, int id) {
        for (User u : users) {
            if (u.getId() == id) return true;
        }
        return false;
    }

    public static final ViewModelInitializer<IncidentCreationViewModel> initializer = new ViewModelInitializer<>(
            IncidentCreationViewModel.class,
            creationExtras -> {
                EmergencyLink app = (EmergencyLink) creationExtras.get(APPLICATION_KEY);
                assert app != null;
                SavedStateHandle savedStateHandle = createSavedStateHandle(creationExtras);

                return new IncidentCreationViewModel(app.getUserService(), app.getIncidentService(),
                        app.getDispatchService(), app.getLoginService(), app::getSessionToken,
                        app.getAddressService());
            }
    );

    public IncidentCreationResult createIncident(
            String title,
            String location,
            String description,
            IncidentStatus status,
            IncidentType type,
            IncidentPriority priority,
            User selectedResponder) {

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
        // 2. Assign the responder if one was selected;
        if(selectedResponder !=null){
            incident.addAssignedResponder(selectedResponder.getId());
        }
        // 3. Save the incident.
        try {
            Incident createdIncident = dispatchService.createIncident(incident,onTokenIssued.get());


            return IncidentCreationResult.success(createdIncident);

        } catch (InvalidIncidentException
                 | FirstResponderUnavailableException
                 | UserTypeMismatchException
                 | IncidentDoesNotExistException
                 | IllegalStateException
                 | IllegalArgumentException e) {
            return IncidentCreationResult.failure(e.getMessage());
        }
    }

    public IncidentCreationResult updateIncident(
            int incidentId,
            String title,
            String location,
            String description,
            IncidentStatus status,
            IncidentType type,
            IncidentPriority priority,
            User selectedResponder) {

        try {
            // Retrieve the existing incident.
            Incident incident = incidentService.getById(incidentId);

            if (incident == null) {
                return IncidentCreationResult.failure(
                        "Incident not found."
                );
            }

            // Update the editable fields while preserving the ID.
            Incident newIncident = new Incident(incidentId, title,description,location,status,type,priority,null);
            if (selectedResponder != null) {
                // The user chose a responder: use only that one.
                newIncident.addAssignedResponder(selectedResponder.getId());
            }
            // Validate and persist through the business layer.
            dispatchService.updateIncident(newIncident,onTokenIssued.get());

            return IncidentCreationResult.success(newIncident);

        } catch (InvalidIncidentException
                 | FirstResponderUnavailableException
                 | UserTypeMismatchException
                 | IncidentDoesNotExistException
                 | IllegalStateException
                 | IllegalArgumentException e) {
            return IncidentCreationResult.failure(e.getMessage());
        }
    }
    /**
     * Deletes an incident after confirming the logged-in user's password.
     * @return null if deleted, otherwise a message to show the user
     */
    public String deleteIncident(int incidentId, String password) {
        SessionToken token = onTokenIssued.get();
        if (token == null) return "You must be logged in to delete an incident.";

        try {
            // Always use the logged-in user's name from the session, never a typed one.
            loginService.authenticate(token.getUserName(), password);
        } catch (InvalidLoginException | InvalidCredentialException e) {
            return "Incorrect password.";
        }

        try {
            dispatchService.deleteIncident(incidentId, token);
            return null;
        } catch (RuntimeException e) {
            return e.getMessage();
        }
    }

    public AddressService getAddressService(){return this.addressService;}
}
