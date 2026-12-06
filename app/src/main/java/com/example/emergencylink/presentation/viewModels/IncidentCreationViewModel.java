package com.example.emergencylink.presentation.viewModels;

import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.Exceptions.FirstResponderUnavailableException;
import com.example.emergencylink.Exceptions.IncidentDoesNotExistException;
import com.example.emergencylink.Exceptions.InvalidCredentialException;
import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.Exceptions.InvalidLoginException;
import com.example.emergencylink.Exceptions.UnitDoesNotExistException;
import com.example.emergencylink.business.services.AddressService;
import com.example.emergencylink.business.services.DispatchService;
import com.example.emergencylink.business.services.IncidentService;
import com.example.emergencylink.business.services.LoginService;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.objects.Unit;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * View model for the incident creation activity
 */
public class IncidentCreationViewModel extends ViewModel {

    private final IncidentService incidentService;
    private final DispatchService dispatchService;
    private final LoginService loginService;
    private final AddressService addressService;
    private final Supplier<SessionToken> onTokenIssued;

    public IncidentCreationViewModel(IncidentService incidentService, DispatchService dispatchService,
                                     LoginService loginService, Supplier<SessionToken> onTokenIssued,
                                     AddressService addressService){
        this.incidentService = incidentService;
        this.dispatchService = dispatchService;
        this.loginService = loginService;
        this.onTokenIssued = onTokenIssued;
        this.addressService = addressService;
    }

    public Incident getIncidentById(int incidentId) {
        return incidentService.getById(incidentId);
    }

    /**
     * Gets the units the form may offer for an incident of this type.
     * @param type the incident type to match
     * @param incident the incident being edited, or null when creating
     * @return units that are available now, plus the units the incident already has
     */
    public List<Unit> getAvailableUnits(IncidentType type, Incident incident) {
        List<Integer> current = incident == null ? new ArrayList<>() : incident.getAssignedUnits();
        return dispatchService.getAvailableUnits(type, current);
    }

    public static final ViewModelInitializer<IncidentCreationViewModel> initializer = new ViewModelInitializer<>(
            IncidentCreationViewModel.class,
            creationExtras -> {
                EmergencyLink app = (EmergencyLink) creationExtras.get(APPLICATION_KEY);
                assert app != null;
                return new IncidentCreationViewModel(app.getIncidentService(), app.getDispatchService(),
                        app.getLoginService(), app::getSessionToken, app.getAddressService());
            }
    );

    public IncidentCreationResult createIncident(String title, String location, String description,
                                                 IncidentStatus status, IncidentType type,
                                                 IncidentPriority priority, List<Unit> selectedUnits) {
        Incident incident = new Incident(Incident.NEW_ID, title, description, location, status, type, priority);
        for (Unit unit : selectedUnits) incident.addAssignedUnit(unit.getId());
        try {
            return IncidentCreationResult.success(
                    dispatchService.createIncident(incident, onTokenIssued.get()));
        } catch (InvalidIncidentException
                 | FirstResponderUnavailableException
                 | UnitDoesNotExistException
                 | IncidentDoesNotExistException
                 | IllegalStateException
                 | IllegalArgumentException e) {
            return IncidentCreationResult.failure(e.getMessage());
        }
    }

    public IncidentCreationResult updateIncident(int incidentId, String title, String location,
                                                 String description, IncidentStatus status,
                                                 IncidentType type, IncidentPriority priority,
                                                 List<Unit> selectedUnits) {
        try {
            if (incidentService.getById(incidentId) == null) {
                return IncidentCreationResult.failure("Incident not found.");
            }
            Incident newIncident = new Incident(incidentId, title, description, location, status, type, priority);
            for (Unit unit : selectedUnits) newIncident.addAssignedUnit(unit.getId());
            dispatchService.updateIncident(newIncident, onTokenIssued.get());
            return IncidentCreationResult.success(newIncident);
        } catch (InvalidIncidentException
                 | FirstResponderUnavailableException
                 | UnitDoesNotExistException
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