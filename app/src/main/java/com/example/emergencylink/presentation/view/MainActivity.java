package com.example.emergencylink.presentation.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentSortOption;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.presentation.components.SystemBarInsets;
import com.example.emergencylink.presentation.view.IncidentCreationActivity;
import com.example.emergencylink.presentation.view.MainViewInitializer;

import androidx.activity.ComponentActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emergencylink.presentation.view.IncidentAdapter;
import com.example.emergencylink.presentation.view.UnitCreationActivity;
import com.example.emergencylink.presentation.view.UnitListActivity;
import com.example.emergencylink.presentation.viewModels.IncidentListViewModel;

import com.example.emergencylink.presentation.view.UserListActivity;
import com.example.emergencylink.presentation.view.HistoryListActivity;

//Android calls onCreate() automatically when it launches MainActivity
public class MainActivity extends ComponentActivity {
    private IncidentListViewModel viewModel;
    private IncidentAdapter incidentAdapter;
    private MainViewInitializer views;

    //calls the parent Activity implementation so Android can initialize the Activity properly.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //tells Android to display the UI defined in activity_main_view.xml
        setContentView(R.layout.activity_main_view);
        SystemBarInsets.applyTo(findViewById(R.id.mainRoot));
        // Creates or retrieves the ViewModel for managing incident data.
        viewModel = new ViewModelProvider(
                this,
                ViewModelProvider.Factory.from(
                        IncidentListViewModel.initializer
                )
        ).get(IncidentListViewModel.class);

        // Finds the RecyclerView from the XML layout.
        RecyclerView recyclerView =
                findViewById(R.id.recyclerViewIncidents);

        // Displays incidents in a vertical list.
        recyclerView.setLayoutManager(
                new LinearLayoutManager(this));

        // Creates the adapter to connect incident data to the views.
        // Tapping a row edits the incident; its map button shows it on the map.
        incidentAdapter = new IncidentAdapter(
                incident -> showIncidentEdit(incident.getId()),
                incident -> showMap(incident.getId()));

        // Attaches the adapter to the RecyclerView.
        recyclerView.setAdapter(incidentAdapter);

        //Initialize MainView
        views = new MainViewInitializer(this);
        views.getAssignedOnlyCheckBox().setChecked(viewModel.isAssignedOnly());
        // Load the initial incident list.
        viewModel.loadIncidents();


        //Setting Listeners
        views.getCreateButton().setOnClickListener(view -> showIncidentCreation());
        views.getViewUsersButton().setOnClickListener(view -> showUsers());
        views.getViewHistoryButton().setOnClickListener(view -> showHistory());
        views.getViewUnitButton().setOnClickListener(view -> showUnits());
        views.getUnitCreateButton().setOnClickListener(view -> showUnitCreation());
        views.getViewMapButton().setOnClickListener(view -> showMap(viewModel.getVisibleIncidentIds()));
        views.getViewQueueButton().setOnClickListener(view -> showQueue());
        views.getAssignedOnlyCheckBox().setOnCheckedChangeListener((button, isChecked) -> {
            viewModel.setAssignedOnly(isChecked);
            updateToggleLabel();
        });

        // Re-apply the filters whenever any spinner selection changes.
        AdapterView.OnItemSelectedListener filterListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                applyFilters();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };
        // Attach the listener to the filter/sort spinners and wire up the Clear button.
        views.getTypeFilterSpinner().setOnItemSelectedListener(filterListener);
        views.getStatusFilterSpinner().setOnItemSelectedListener(filterListener);
        views.getPriorityFilterSpinner().setOnItemSelectedListener(filterListener);
        views.getSortSpinner().setOnItemSelectedListener(filterListener);
        views.getClearFiltersButton().setOnClickListener(v -> views.resetFilters());
        // Show or hide the filter/sort controls.
        views.getToggleFiltersButton().setOnClickListener(v -> {
            boolean show = views.getFiltersPanel().getVisibility() != View.VISIBLE;
            views.getFiltersPanel().setVisibility(show ? View.VISIBLE : View.GONE);
            updateToggleLabel();
        });


        // Refresh the list and show the empty message when nothing matches.
        viewModel.getIncidents().observe(this, incidents -> {
            incidentAdapter.setIncidents(incidents);
            views.getNoIncidentsText().setVisibility(
                    incidents.isEmpty() ? View.VISIBLE : View.GONE);
        });

    }

    // Reads the spinner selections, converts them to enums (null = "All"),
    // and asks the ViewModel to reload the list with them.
    private void applyFilters() {
        int typePos = views.getTypeFilterSpinner().getSelectedItemPosition();
        int statusPos = views.getStatusFilterSpinner().getSelectedItemPosition();
        int priorityPos = views.getPriorityFilterSpinner().getSelectedItemPosition();
        int sortPos = views.getSortSpinner().getSelectedItemPosition();

        IncidentType type = typePos == 0 ? null : IncidentType.values()[typePos - 1];
        IncidentStatus status = statusPos == 0 ? null : IncidentStatus.values()[statusPos - 1];
        IncidentPriority priority = priorityPos == 0 ? null : IncidentPriority.values()[priorityPos - 1];
        IncidentSortOption sort = IncidentSortOption.values()[sortPos]; // no offset

        viewModel.setFilters(type, status, priority, sort);
        updateToggleLabel();
    }

    // Keeps the toggle button's text in sync: an arrow for open/closed, and a
    // "(active)" note so a collapsed panel can't hide a filter that's still on.
    private void updateToggleLabel() {
        boolean open = views.getFiltersPanel().getVisibility() == View.VISIBLE;
        boolean active = views.getTypeFilterSpinner().getSelectedItemPosition() != 0
                || views.getStatusFilterSpinner().getSelectedItemPosition() != 0
                || views.getPriorityFilterSpinner().getSelectedItemPosition() != 0
                || views.getAssignedOnlyCheckBox().isChecked();

        String label = "Filter & Sort" + (active ? " (active)" : "");
        views.getToggleFiltersButton().setText(label + (open ? " ▴" : " ▾"));
    }

    // Navigates from the main screen to the incident creation screen.
    private void showIncidentCreation() {
        // Opens the incident creation screen.
        this.startActivity(new Intent(this, IncidentCreationActivity.class));
    }

    private void showUnitCreation() {
        // Opens the incident creation screen.
        this.startActivity(new Intent(this, UnitCreationActivity.class));
    }

    // Navigates from the main screen to the users list screen.
    private void showUsers() {
        startActivity(new Intent(this, UserListActivity.class));
    }

    // Navigates from the main screen to the incident history screen.
    private void showHistory() {
        startActivity(new Intent(this, HistoryListActivity.class));
    }
    private void showUnits() {
        startActivity(new Intent(this, UnitListActivity.class));
    }
    // Opens the map with a pin for each of the given incidents.
    private void showMap(int... incidentIds){startActivity(MapActivity.newIntent(this, incidentIds));}
    /** Navigates from the main screen to the queue of incidents waiting for a unit. */
    private void showQueue() {startActivity(new Intent(this, QueueActivity.class));}

    // Called whenever the Activity returns to the mainScreen.
    @Override
    protected void onResume() {
        super.onResume();

        if (viewModel != null) {
            viewModel.loadIncidents();
        }
    }

    private void showIncidentEdit(int incidentId) {
        Intent intent = new Intent(
                this,
                IncidentCreationActivity.class
        );

        // Pass the selected incident's ID to the form.
        intent.putExtra("INCIDENT_ID", incidentId);

        startActivity(intent);
    }
}
