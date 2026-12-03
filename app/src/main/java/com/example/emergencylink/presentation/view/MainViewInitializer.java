package com.example.emergencylink.presentation.view;

import android.app.Activity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Spinner;
import android.widget.TextView;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.DisplayableEnum;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentSortOption;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;

import java.util.ArrayList;
import java.util.List;


public class MainViewInitializer {

    // The Create Incident button on the main screen.
    private final Button createButton;
    private final Button createUnitButton;
    // The View First Responders button on the main screen.
    private final Button viewUsersButton;
    // The History button on the main screen.
    private final Button viewHistoryButton;
    private final Button viewUnitButton;
    private final Spinner typeFilterSpinner, statusFilterSpinner, priorityFilterSpinner, sortSpinner;
    private final Button clearFiltersButton;
    private final TextView noIncidentsText;
    private final Button toggleFiltersButton;
    private final View filtersPanel;
    private final Button viewMapButton;
    // The "assigned only" checkbox inside the filter panel.
    private final CheckBox assignedOnlyCheckBox;
    // The View Queue button on the main screen.
    private final Button viewQueueButton;
    // Receives the Activity whose views need to be initialized.
    public MainViewInitializer(Activity activity) {
        // Find the Create Incident button in the main screen layout.
        createButton = activity.findViewById(R.id.btnCreateIncident);
        createUnitButton = activity.findViewById(R.id.btnCreateUnit);
        viewUsersButton = activity.findViewById(R.id.btnViewUsers);
        viewHistoryButton = activity.findViewById(R.id.btnViewHistory);
        typeFilterSpinner = activity.findViewById(R.id.spinnerFilterType);
        statusFilterSpinner = activity.findViewById(R.id.spinnerFilterStatus);
        priorityFilterSpinner = activity.findViewById(R.id.spinnerFilterPriority);
        sortSpinner = activity.findViewById(R.id.spinnerSort);
        clearFiltersButton = activity.findViewById(R.id.btnClearFilters);
        noIncidentsText = activity.findViewById(R.id.textNoIncidents);
        toggleFiltersButton = activity.findViewById(R.id.btnToggleFilters);
        filtersPanel = activity.findViewById(R.id.layoutFilters);
        viewUnitButton = activity.findViewById(R.id.btnViewUnits);
        viewMapButton = activity.findViewById(R.id.btnViewMap);
        assignedOnlyCheckBox = activity.findViewById(R.id.checkAssignedOnly);
        viewQueueButton = activity.findViewById(R.id.btnViewQueue);


        setupSpinner(activity, typeFilterSpinner, IncidentType.values(), "All Types");
        setupSpinner(activity, statusFilterSpinner, IncidentStatus.values(), "All Statuses");
        setupSpinner(activity, priorityFilterSpinner, IncidentPriority.values(), "All Priorities");
        setupSpinner(activity, sortSpinner, IncidentSortOption.values(), null); // no "All" entry
    }

    // Gives the Activity access to the button so it can attach behavior.
    public Button getCreateButton() {
        return createButton;
    }
    public Button getUnitCreateButton() {
        return createUnitButton;
    }
    public Button getViewUsersButton() {
        return viewUsersButton;
    }
    public Button getViewHistoryButton() {
        return viewHistoryButton;
    }
    public Button getViewUnitButton() {
        return viewUnitButton;
    }
    public Spinner getTypeFilterSpinner(){return typeFilterSpinner;}
    public Spinner getStatusFilterSpinner(){return statusFilterSpinner;}
    public Spinner getSortSpinner(){return sortSpinner;}
    public Spinner getPriorityFilterSpinner(){return priorityFilterSpinner;}
    public Button getClearFiltersButton(){return clearFiltersButton;}
    public TextView getNoIncidentsText(){return noIncidentsText;}
    public Button getToggleFiltersButton() { return toggleFiltersButton; }
    public View getFiltersPanel() { return filtersPanel; }
    public Button getViewMapButton(){return viewMapButton;}
    public CheckBox getAssignedOnlyCheckBox() { return assignedOnlyCheckBox; }
    public Button getViewQueueButton() { return viewQueueButton; }

    // Fills a spinner with the display names of an enum's values.
    // If allLabel is given (e.g. "All Types"), it is added as the first option
    // so the user can clear that filter; pass null for spinners without one (sort).
    private void setupSpinner(Activity activity, Spinner spinner,
                              DisplayableEnum[] values, String allLabel) {
        List<String> options = new ArrayList<>();
        if (allLabel != null) options.add(allLabel);
        for (DisplayableEnum v : values) options.add(v.getDisplayValue());

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                activity, android.R.layout.simple_spinner_item, options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    // Puts every spinner back to its first option: "All" for the filters and the
    // default sort (Priority, highest first). Each selection change triggers the
    // spinner listener, which reloads the list. Also resets the assignedOnly.
    public void resetFilters() {
        typeFilterSpinner.setSelection(0);
        statusFilterSpinner.setSelection(0);
        priorityFilterSpinner.setSelection(0);
        sortSpinner.setSelection(0);
        assignedOnlyCheckBox.setChecked(true);
    }
}