package com.example.emergencylink.presentation.viewModels;

import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.business.services.UnitService;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;

import java.util.ArrayList;
import java.util.List;

public class UnitListViewModel extends ViewModel {
    private final UnitService unitService;
    private IncidentType incidentTypeFilter = null;
    private final MutableLiveData<List<UnitListItems>> units = new MutableLiveData<>(new ArrayList<>());
    private final UserService userService;
    public UnitListViewModel(UnitService unitService,UserService userService) {
        this.unitService = unitService;
        this.userService = userService;
    }
    public LiveData<List<UnitListItems>> getUnits() {
        return units;
    }
    public IncidentType getIncidentTypeFilter() { return incidentTypeFilter; }

    public void setIncidentTypeFilter(IncidentType incidentType) {
        if (this.incidentTypeFilter == incidentType) return;
        this.incidentTypeFilter = incidentType;
        loadUnits();
    }

    public void loadUnits() {
        List<Unit> filtered = unitService.find(incidentTypeFilter);
        List<UnitListItems> items = new ArrayList<>();

        for (Unit unit : filtered) {
            items.add(new UnitListItems(unit, getResponderNames(unit)));
        }
        units.setValue(items);
    }

    private String getResponderNames(Unit unit) {
        List<Integer> responderIds = unit.getAssignedResponders();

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
    public static final ViewModelInitializer<UnitListViewModel>
            initializer = new ViewModelInitializer<>(
            UnitListViewModel.class,
            creationExtras -> {
                EmergencyLink app =
                        (EmergencyLink) creationExtras.get(APPLICATION_KEY);

                if (app == null) {
                    throw new IllegalStateException(
                            "Application is not available");
                }

                return new UnitListViewModel(app.getUnitService(),app.getUserService());
            }
    );
}
