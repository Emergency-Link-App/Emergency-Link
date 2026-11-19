package com.example.emergencylink.presentation.viewModels;

import static androidx.lifecycle.SavedStateHandleSupport.createSavedStateHandle;
import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.Exceptions.IdAlreadyExists;
import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.Exceptions.InvalidUnitException;
import com.example.emergencylink.Exceptions.UnitDoesNotExistException;
import com.example.emergencylink.business.services.UnitService;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;

import java.util.ArrayList;
import java.util.List;

public class UnitCreationViewModel extends ViewModel {
    private final UserService userService;
    private final UnitService unitService;

    public UnitCreationViewModel(UserService userService, UnitService unitService) {
        this.userService = userService;
        this.unitService = unitService;
    }

    public Unit getUnitById(int unitId) {
        return unitService.getById(unitId);
    }

    public List<User> getFirstResponders(IncidentType type, Unit unit) {
        // Getting available first responders
        List<User> users = new ArrayList<>();
        users.addAll(userService.findUsers(UserType.FirstResponder, CallStatus.Available, type));
        users.addAll(userService.findUsers(UserType.FirstResponder, CallStatus.Responding, type));


        // When editing with the unit's original type, keep its current responder(s) selectable.
        if (unit != null && unit.getUnitType() == type) {
            for (Integer assignedId : unit.getAssignedResponders()) {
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

    public String getResponderNames(Unit unit) {
        if (unit == null) {
            return "Unassigned";
        }
        List<Integer> responderIds = unit.getAssignedResponders();

        if (responderIds.isEmpty()) {
            return "Unassigned";
        }

        StringBuilder names = new StringBuilder("");

        for (Integer responderId : responderIds) {
            User user = userService.getById(responderId);

            if (user != null && user.getUserType() == UserType.FirstResponder) {
                if (names.length() > "".length()) {
                    names.append(", ");
                }

                names.append(user.getFullName());
            }
        }

        if (names.length() == "".length()) {
            names.append("No responder details available");
        }

        return names.toString();
    }
    private boolean containsUser(List<User> users, int id) {
        for (User u : users) {
            if (u.getId() == id) return true;
        }
        return false;
    }

    public static final ViewModelInitializer<UnitCreationViewModel> initializer = new ViewModelInitializer<>(
            UnitCreationViewModel.class,
            creationExtras -> {
                EmergencyLink app = (EmergencyLink) creationExtras.get(APPLICATION_KEY);
                assert app != null;
                SavedStateHandle savedStateHandle = createSavedStateHandle(creationExtras);

                return new UnitCreationViewModel(app.getUserService(), app.getUnitService());
            }
    );

    public UnitCreationResult createUnit(
            String unitName,
            IncidentType type,
            String assignedLocation,
            User selectedResponder) {

        // Construct the unit.
        Unit unit = new Unit(
                0,
                unitName,
                type,
                assignedLocation
        );
        // 2. Assign the responder if one was selected;
        if(selectedResponder !=null){
            unit.addAssignedResponder(selectedResponder.getId());
        }
        // 3. Save the unit.
        try {
            Unit createdUnit = unitService.add(unit);


            return UnitCreationResult.success(unit);

        } catch (InvalidUnitException
                 | IdAlreadyExists
                 | IllegalArgumentException e) {
            return UnitCreationResult.failure(e.getMessage());
        }
    }


    public UnitCreationResult updateUnit(
            int unitId,
            String unitName,
            IncidentType type,
            String assignedLocation,
            User selectedResponder) {

        try {
            // Retrieve the existing unit.
            Unit unit = unitService.getById(unitId);

            if (unit == null) {
                return UnitCreationResult.failure("Unit not found.");
            }

            // Update the editable fields while preserving existing responders.
            unit.setUnitName(unitName);
            unit.setUnitType(type);
            unit.setAssignedLocation(assignedLocation);

            // Add the selected responder without removing existing assignments.
            if (selectedResponder != null
                    && !unit.getAssignedResponders().contains(selectedResponder.getId())) {
                unit.addAssignedResponder(selectedResponder.getId());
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

}
