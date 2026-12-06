package com.example.emergencylink.presentation.viewModels;

import static androidx.lifecycle.SavedStateHandleSupport.createSavedStateHandle;
import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.Exceptions.IdAlreadyExists;
import com.example.emergencylink.Exceptions.InvalidCredentialException;
import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.Exceptions.InvalidLoginException;
import com.example.emergencylink.Exceptions.InvalidUnitException;
import com.example.emergencylink.Exceptions.UnitDoesNotExistException;
import com.example.emergencylink.business.services.LoginService;
import com.example.emergencylink.business.services.UnitService;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

public class UnitCreationViewModel extends ViewModel {

    private final UserService userService;
    private final UnitService unitService;
    private final LoginService loginService;
    private final Supplier<SessionToken> onTokenIssued;

    public UnitCreationViewModel(UserService userService, UnitService unitService, LoginService loginService,
                                 Supplier<SessionToken> onTokenIssued) {
        this.userService = userService;
        this.unitService = unitService;
        this.loginService = loginService;
        this.onTokenIssued = onTokenIssued;
    }

    public Unit getUnitById(int unitId) {
        return unitService.getById(unitId);
    }

    public List<User> getFirstResponders(IncidentType type, Unit unit) {

        List<User> users = new ArrayList<>();

        // Get available first responders.
        addUniqueUsers(users, userService.findUsers(
                UserType.FirstResponder,
                CallStatus.Available,
                type
        ));

        // Get responders who are currently responding.
        addUniqueUsers(users, userService.findUsers(
                UserType.FirstResponder,
                CallStatus.Responding,
                type
        ));
        // A responder can be in only one unit: leave out anyone who belongs to a different unit.
        Set<Integer> inOtherUnits = unitService.getRespondersInOtherUnits(
                unit == null ? Unit.NEW_ID : unit.getId()).keySet();
        users.removeIf(user -> inOtherUnits.contains(user.getId()));

        // Keep the unit's existing responders selectable when editing.
        if (unit != null && unit.getUnitType() == type) {
            for (Integer assignedId : unit.getAssignedResponders()) {

                User assigned = userService.getById(assignedId);

                if (assigned != null
                        && assigned.getUserType() == UserType.FirstResponder
                        && !containsUser(users, assigned.getId())) {

                    users.add(0, assigned);
                }
            }
        }

        return users;
    }

    // Add users without adding duplicate IDs.
    private void addUniqueUsers(List<User> users, List<User> newUsers) {
        for (User user : newUsers) {
            if (user != null && !containsUser(users, user.getId())) {
                users.add(user);
            }
        }
    }

    public List<User> getAssignedResponderUsers(Unit unit) {

        List<User> responders = new ArrayList<>();

        if (unit == null) {
            return responders;
        }

        for (Integer responderId : unit.getAssignedResponders()) {

            User user = userService.getById(responderId);

            if (user != null
                    && user.getUserType() == UserType.FirstResponder) {
                responders.add(user);
            }
        }

        return responders;
    }

    public String getResponderNames(Unit unit) {

        if (unit == null || unit.getAssignedResponders().isEmpty()) {
            return "Unassigned";
        }

        StringBuilder names = new StringBuilder();

        for (Integer responderId : unit.getAssignedResponders()) {

            User user = userService.getById(responderId);

            if (user != null && user.getUserType() == UserType.FirstResponder) {

                if (names.length() > 0) {
                    names.append(", ");
                }

                names.append(user.getFullName());
            }
        }

        if (names.length() == 0) {
            return "No responder details available";
        }

        return names.toString();
    }

    private boolean containsUser(List<User> users, int id) {
        return users.stream()
                .anyMatch(user -> user.getId() == id);
    }

    public static final ViewModelInitializer<UnitCreationViewModel> initializer =
            new ViewModelInitializer<>(
                    UnitCreationViewModel.class,
                    creationExtras -> {

                        EmergencyLink app =
                                (EmergencyLink) creationExtras.get(APPLICATION_KEY);

                        assert app != null;

                        SavedStateHandle savedStateHandle =
                                createSavedStateHandle(creationExtras);

                        return new UnitCreationViewModel(
                                app.getUserService(),
                                app.getUnitService(),
                                app.getLoginService(),
                                app::getSessionToken
                        );
                    }
            );

    // CREATE UNIT
    public UnitCreationResult createUnit(
            String unitName,
            IncidentType type,
            String assignedLocation,
            List<User> selectedResponders,CallStatus status) {

        Unit unit = new Unit(
                0,
                unitName,
                type,
                assignedLocation,
                status
        );

        // Assign every selected responder.
        if (selectedResponders != null) {
            for (User responder : selectedResponders) {
                if (responder != null) {
                    unit.addAssignedResponder(responder.getId());
                }
            }
        }

        try {
            Unit createdUnit = unitService.add(unit);

            return UnitCreationResult.success(createdUnit);

        } catch (InvalidUnitException
                 | IdAlreadyExists
                 | IllegalArgumentException e) {

            return UnitCreationResult.failure(e.getMessage());
        }
    }

    // UPDATE UNIT
    public UnitCreationResult updateUnit(
            int unitId,
            String unitName,
            IncidentType type,
            String assignedLocation,
            List<User> selectedResponders) {

        try {

            // Retrieve the existing unit.
            Unit unit = unitService.getById(unitId);

            if (unit == null) {
                return UnitCreationResult.failure("Unit not found.");
            }

            // Update the unit's basic information.
            unit.setUnitName(unitName);
            unit.setUnitType(type);
            unit.setAssignedLocation(assignedLocation);

            // Replace the old assignments with the selected responders.
            unit.clearAssignedResponders();

            if (selectedResponders != null) {
                for (User responder : selectedResponders) {
                    if (responder != null) {
                        unit.addAssignedResponder(responder.getId());
                    }
                }
            }

            // Save the updated unit.
            unitService.update(unit);

            return UnitCreationResult.success(unit);

        } catch (InvalidUnitException
                 | InvalidIdException
                 | UnitDoesNotExistException
                 | IllegalArgumentException e) {

            return UnitCreationResult.failure(e.getMessage());
        }
    }

    public String deleteUnit(int unitId, String password){
        SessionToken token = onTokenIssued.get();
        if(token ==null) return "You must be logged in to delete a unit.";

        try{
            loginService.authenticate(token.getUserName(), password);

        } catch (InvalidLoginException | InvalidCredentialException e) {
            return "Incorrect password.";
        }

        try {
            unitService.delete(unitId);
            return null;
        } catch (RuntimeException e) {
            return e.getMessage();
        }

    }
}
