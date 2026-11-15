package com.example.emergencylink.presentation;

import android.content.Intent;
import android.os.Bundle;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.presentation.Util.SessionHelper;
import com.example.emergencylink.presentation.view.IncidentCreationActivity;
import com.example.emergencylink.presentation.view.MainViewInitializer;

import androidx.activity.ComponentActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emergencylink.presentation.view.IncidentAdapter;
import com.example.emergencylink.presentation.viewModels.IncidentListViewModel;

import com.example.emergencylink.presentation.view.UserListActivity;

//Android calls onCreate() automatically when it launches MainActivity
public class MainActivity extends ComponentActivity {
    private IncidentListViewModel viewModel;
    private IncidentAdapter incidentAdapter;

    //calls the parent Activity implementation so Android can initialize the Activity properly.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //tells Android to display the UI defined in activity_main_view.xml
        setContentView(R.layout.activity_main_view);

        // get session token
        SessionToken token = SessionHelper.GetSession(this);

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
        incidentAdapter = new IncidentAdapter(incident -> showIncidentEdit(incident.getId()));

        // Attaches the adapter to the RecyclerView.
        recyclerView.setAdapter(incidentAdapter);

        // Observe changes to the incident list.
        viewModel.getIncidents().observe(this, incidents -> {
            incidentAdapter.setIncidents(incidents);
        });

        // Load the initial incident list.
        viewModel.loadIncidents();

        //Initialize MainView
        MainViewInitializer views = new MainViewInitializer(this);

        //Setting Listeners
        views.getCreateButton().setOnClickListener(view -> showIncidentCreation());
        views.getViewUsersButton().setOnClickListener(view -> showUsers());
    }

    // Navigates from the main screen to the incident creation screen.
    private void showIncidentCreation() {
        // Opens the incident creation screen.
        this.startActivity(new Intent(this, IncidentCreationActivity.class));
    }

    // Navigates from the main screen to the users list screen.
    private void showUsers() {
        startActivity(new Intent(this, UserListActivity.class));
    }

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
