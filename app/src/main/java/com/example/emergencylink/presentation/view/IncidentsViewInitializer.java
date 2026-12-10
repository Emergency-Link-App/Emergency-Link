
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

public class IncidentsViewInitializer {

    // Incident screen buttons.
    private final Button createButton;
    private final Button viewMapButton;
    private final Button toggleFiltersButton;
    private final Button clearFiltersButton;
    private final Button viewQueueButton;

    // Incident filters and sorting.
    private final Spinner typeFilterSpinner;
    private final Spinner statusFilterSpinner;
    private final Spinner priorityFilterSpinner;
    private final Spinner sortSpinner;
    // Hides incidents with no unit when checked.
    private final CheckBox assignedOnlyCheckBox;

    // Incident list views.
    private final TextView noIncidentsText;
    private final View filtersPanel;

    // Initialize the views using the Activity.
    public IncidentsViewInitializer(Activity activity) {

        createButton = activity.findViewById(R.id.btnCreateIncident);
        viewMapButton = activity.findViewById(R.id.btnViewMap);
        viewQueueButton = activity.findViewById(R.id.btnViewQueue);

        toggleFiltersButton = activity.findViewById(R.id.btnToggleFilters);
        clearFiltersButton = activity.findViewById(R.id.btnClearFilters);

        typeFilterSpinner = activity.findViewById(R.id.spinnerFilterType);
        statusFilterSpinner = activity.findViewById(R.id.spinnerFilterStatus);
        priorityFilterSpinner = activity.findViewById(R.id.spinnerFilterPriority);
        sortSpinner = activity.findViewById(R.id.spinnerSort);
        assignedOnlyCheckBox = activity.findViewById(R.id.checkAssignedOnly);

        noIncidentsText = activity.findViewById(R.id.textNoIncidents);
        filtersPanel = activity.findViewById(R.id.layoutFilters);

        // Populate the filter and sort spinners.
        setupSpinner(activity, typeFilterSpinner,
                IncidentType.values(), "All Types");

        setupSpinner(activity, statusFilterSpinner,
                IncidentStatus.values(), "All Statuses");

        setupSpinner(activity, priorityFilterSpinner,
                IncidentPriority.values(), "All Priorities");

        setupSpinner(activity, sortSpinner,
                IncidentSortOption.values(), null);
    }

    // Return the Create Incident button.
    public Button getCreateButton() {
        return createButton;
    }

    // Return the View Map button.
    public Button getViewMapButton() {
        return viewMapButton;
    }

    public Button getViewQueueButton() {return viewQueueButton;}

    // Return the filter toggle button.
    public Button getToggleFiltersButton() {
        return toggleFiltersButton;
    }

    // Return the Clear Filters button.
    public Button getClearFiltersButton() {
        return clearFiltersButton;
    }

    // Return the filter spinners.
    public Spinner getTypeFilterSpinner() {
        return typeFilterSpinner;
    }

    public Spinner getStatusFilterSpinner() {
        return statusFilterSpinner;
    }

    public Spinner getPriorityFilterSpinner() {
        return priorityFilterSpinner;
    }

    public Spinner getSortSpinner() {
        return sortSpinner;
    }

    // Return the "assigned incidents only" checkbox.
    public CheckBox getAssignedOnlyCheckBox() {
        return assignedOnlyCheckBox;
    }

    // Return the empty incident message.
    public TextView getNoIncidentsText() {
        return noIncidentsText;
    }

    // Return the filter panel.
    public View getFiltersPanel() {
        return filtersPanel;
    }

    // Populate a spinner using the display values of an enum.
    private void setupSpinner(
            Activity activity,
            Spinner spinner,
            DisplayableEnum[] values,
            String allLabel
    ) {

        List<String> options = new ArrayList<>();

        if (allLabel != null) {
            options.add(allLabel);
        }

        for (DisplayableEnum value : values) {
            options.add(value.getDisplayValue());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                activity,
                android.R.layout.simple_spinner_item,
                options
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinner.setAdapter(adapter);
    }

    // Reset all filters and sorting to their default selections.
    public void resetFilters() {
        typeFilterSpinner.setSelection(0);
        statusFilterSpinner.setSelection(0);
        priorityFilterSpinner.setSelection(0);
        sortSpinner.setSelection(0);
        assignedOnlyCheckBox.setChecked(true);
    }
}
