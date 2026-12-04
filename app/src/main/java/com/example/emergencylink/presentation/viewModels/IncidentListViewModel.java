package com.example.emergencylink.presentation.viewModels;

import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.business.services.IncidentService;
import com.example.emergencylink.business.services.UnitService;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentSortOption;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.Unit;

import java.util.ArrayList;
import java.util.List;

// ViewModel that provides incident data to the UI.
public class IncidentListViewModel extends ViewModel {

    // Service used to retrieve incident data.
    private final IncidentService incidentService;
    private final MutableLiveData<List<IncidentListItem>> incidents = new MutableLiveData<>(new ArrayList<>());
    private final UnitService unitService;

    private IncidentType typeFilter = null;
    private IncidentStatus statusFilter = null;
    private IncidentPriority priorityFilter = null;
    private IncidentSortOption sortOption = IncidentSortOption.PRIORITY_HIGH_FIRST;
    // Hides incidents with no unit assigned. On by default; unassigned incidents show on the queue screen.
    private boolean assignedOnly = true;

    /**
     * Creates the view model.
     * @param incidentService used to load incidents
     * @param unitService used to look up the name of each incident's unit
     */
    public IncidentListViewModel(IncidentService incidentService, UnitService unitService) {
        this.incidentService = incidentService;
        this.unitService = unitService;
    }

    // Saves the selected filters and sort order, then reloads the incident list with them.
    // A null filter means "any". The selections are kept here so they persist when the
    // list is reloaded (e.g. in onResume).
    public void setFilters(IncidentType type, IncidentStatus status,
                           IncidentPriority priority, IncidentSortOption sort) {
        this.typeFilter = type;
        this.statusFilter = status;
        this.priorityFilter = priority;
        this.sortOption = sort;
        loadIncidents();
    }

    /**
     * Turns the "assigned incidents only" filter on or off and reloads the list.
     * @param assignedOnly true to hide incidents that have no unit assigned
     */
    public void setAssignedOnly(boolean assignedOnly) {
        this.assignedOnly = assignedOnly;
        loadIncidents();
    }

    /**
     * @return true if incidents without a unit are currently hidden
     */
    public boolean isAssignedOnly() {
        return assignedOnly;
    }

    // Retrieve all incidents from the service.
    public LiveData<List<IncidentListItem>> getIncidents() {
        return incidents;
    }

    public void loadIncidents() {
        List<Incident> filtered = incidentService.find(
                typeFilter, statusFilter, priorityFilter, sortOption);
        List<IncidentListItem> items = new ArrayList<>();

        for (Incident incident : filtered) {
            if (assignedOnly && incident.getAssignedUnitId() == Incident.NO_UNIT) continue;
            items.add(new IncidentListItem(incident, getUnitLabel(incident)));
        }
        incidents.setValue(items);
    }

    /**
     * Builds the text shown on an incident row for its assigned units.
     * @param incident the incident to describe
     * @return "Assigned units: Unassigned", or the unit names separated by commas
     */
    private String getUnitLabel(Incident incident) {
        List<String> names = new ArrayList<>();
        for (int unitId : incident.getAssignedUnits()) {
            Unit unit = unitService.getById(unitId);
            if (unit != null) names.add(unit.getUnitName());
        }
        if (incident.getAssignedUnits().isEmpty()) return "Assigned units: Unassigned";
        return "Assigned units: " + (names.isEmpty() ? "No unit details available" : String.join(", ", names));
    }

    // Defines how Android creates the ViewModel.
    public static final ViewModelInitializer<IncidentListViewModel>
            initializer = new ViewModelInitializer<>(
            IncidentListViewModel.class,
            creationExtras -> {
                EmergencyLink app = (EmergencyLink) creationExtras.get(APPLICATION_KEY);
                if (app == null) {
                    throw new IllegalStateException("Application is not available");
                }
                return new IncidentListViewModel(app.getIncidentService(), app.getUnitService());
            }
    );

    /**
     * @return ids of the incidents currently shown in the list (after filters)
     */
    public int[] getVisibleIncidentIds() {
        List<IncidentListItem> items = incidents.getValue();
        if (items == null) return new int[0];
        int[] ids = new int[items.size()];
        for (int i = 0; i < items.size(); i++) ids[i] = items.get(i).getIncident().getId();
        return ids;
    }
}