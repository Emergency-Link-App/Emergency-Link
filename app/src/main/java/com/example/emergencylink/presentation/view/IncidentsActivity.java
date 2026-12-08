
package com.example.emergencylink.presentation.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;

import androidx.activity.ComponentActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentSortOption;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.presentation.viewModels.IncidentListViewModel;

public class IncidentsActivity extends ComponentActivity {

    private IncidentListViewModel viewModel;
    private IncidentAdapter incidentAdapter;
    private IncidentsViewInitializer views;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Display the incidents screen.
        setContentView(R.layout.activity_incidents);

        // Create or retrieve the incident ViewModel.
        viewModel = new ViewModelProvider(this, ViewModelProvider.Factory.from(IncidentListViewModel.initializer)
        ).get(IncidentListViewModel.class);

        // Find and configure the incident RecyclerView.
        RecyclerView recyclerView = findViewById(R.id.recyclerViewIncidents);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Tapping an incident opens its edit screen.
        // The adapter's map action opens the map for that incident.
        incidentAdapter = new IncidentAdapter(
                incident -> showIncidentEdit(incident.getId()),
                incident -> showMap(incident.getId())
        );

        recyclerView.setAdapter(incidentAdapter);

        // Initialize the incident screen controls.
        views = new IncidentsViewInitializer(this);
        views.getAssignedOnlyCheckBox().setChecked(viewModel.isAssignedOnly());

        // Load the initial incident list.
        viewModel.loadIncidents();

        // Open the incident creation screen.
        views.getCreateButton().setOnClickListener(view -> showIncidentCreation());

        // Open the map with all currently visible incidents.
        views.getViewMapButton().setOnClickListener(view -> showMap(viewModel.getVisibleIncidentIds()));

        views.getViewQueueButton().setOnClickListener(view -> showQueue());

        // Re-apply filters whenever a spinner selection changes.
        AdapterView.OnItemSelectedListener filterListener =
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                        applyFilters();
                    }
                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                };

        views.getTypeFilterSpinner().setOnItemSelectedListener(filterListener);

        views.getStatusFilterSpinner().setOnItemSelectedListener(filterListener);

        views.getPriorityFilterSpinner().setOnItemSelectedListener(filterListener);

        views.getSortSpinner().setOnItemSelectedListener(filterListener);

        // Show or hide incidents that have no unit assigned.
        views.getAssignedOnlyCheckBox().setOnCheckedChangeListener((button, isChecked) -> {
            viewModel.setAssignedOnly(isChecked);
            updateToggleLabel();
        });

        // Reset all filters.
        views.getClearFiltersButton().setOnClickListener(
                v -> views.resetFilters()
        );

        // Show or hide the filter panel.
        views.getToggleFiltersButton().setOnClickListener(v -> {
            boolean show = views.getFiltersPanel().getVisibility() != View.VISIBLE;

            views.getFiltersPanel().setVisibility(
                    show ? View.VISIBLE : View.GONE
            );

            updateToggleLabel();
        });

        // Observe incident changes and update the RecyclerView.
        viewModel.getIncidents().observe(this, incidents -> {
            incidentAdapter.setIncidents(incidents);

            views.getNoIncidentsText().setVisibility(
                    incidents.isEmpty() ? View.VISIBLE : View.GONE
            );
        });
    }

    // Read filter selections and update the ViewModel.
    private void applyFilters() {
        int typePos = views.getTypeFilterSpinner().getSelectedItemPosition();

        int statusPos = views.getStatusFilterSpinner().getSelectedItemPosition();

        int priorityPos = views.getPriorityFilterSpinner().getSelectedItemPosition();

        int sortPos = views.getSortSpinner().getSelectedItemPosition();

        IncidentType type = typePos == 0 ? null : IncidentType.values()[typePos - 1];

        IncidentStatus status = statusPos == 0 ? null : IncidentStatus.values()[statusPos - 1];

        IncidentPriority priority = priorityPos == 0 ? null : IncidentPriority.values()[priorityPos - 1];

        IncidentSortOption sort = IncidentSortOption.values()[sortPos];

        viewModel.setFilters(type, status, priority, sort);

        updateToggleLabel();
    }

    // Update the filter button label.
    private void updateToggleLabel() {
        boolean open = views.getFiltersPanel().getVisibility() == View.VISIBLE;

        boolean active = views.getTypeFilterSpinner().getSelectedItemPosition() != 0
                        || views.getStatusFilterSpinner().getSelectedItemPosition() != 0
                        || views.getPriorityFilterSpinner().getSelectedItemPosition() != 0
                        || !views.getAssignedOnlyCheckBox().isChecked();

        String label = "Filter & Sort" + (active ? " (active)" : "");

        views.getToggleFiltersButton().setText(
                label + (open ? " ▴" : " ▾")
        );
    }

    // Open the incident creation screen.
    private void showIncidentCreation() {
        startActivity(new Intent(this, IncidentCreationActivity.class));
    }

    // Open the map with the given incident IDs.
    private void showMap(int... incidentIds) {
        startActivity(MapActivity.newIntent(this, incidentIds));
    }

    // Open the selected incident for editing.
    private void showIncidentEdit(int incidentId) {
        Intent intent = new Intent(this, IncidentCreationActivity.class);

        intent.putExtra("INCIDENT_ID", incidentId);

        startActivity(intent);
    }

    private void showQueue() {
        Intent intent = new Intent(this, QueueActivity.class);
        startActivity(intent);
    }

    // Refresh the incident list when returning to this screen.
    @Override
    protected void onResume() {
        super.onResume();

        if (viewModel != null) {
            viewModel.loadIncidents();
        }
    }
}
