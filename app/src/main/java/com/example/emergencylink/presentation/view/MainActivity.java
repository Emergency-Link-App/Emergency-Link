
package com.example.emergencylink.presentation.view;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.ComponentActivity;

import com.example.emergencylink.R;

public class MainActivity extends ComponentActivity {

    private MainViewInitializer views;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Display the dashboard.
        setContentView(R.layout.activity_main_view);

        // Initialize dashboard buttons.
        views = new MainViewInitializer(this);

        // Navigate to the four main sections.
        views.getIncidentsButton().setOnClickListener(
                view -> showIncidents()
        );

        views.getUsersButton().setOnClickListener(
                view -> showUsers()
        );

        views.getUnitsButton().setOnClickListener(
                view -> showUnits()
        );

        views.getHistoryButton().setOnClickListener(
                view -> showHistory()
        );
    }

    // Open the incidents screen.
    private void showIncidents() {
        startActivity(new Intent(this, IncidentsActivity.class));
    }

    // Open the users screen.
    private void showUsers() {
        startActivity(new Intent(this, UserListActivity.class));
    }

    // Open the units screen.
    private void showUnits() {
        startActivity(new Intent(this, UnitListActivity.class));
    }

    // Open the history screen.
    private void showHistory() {
        startActivity(new Intent(this, HistoryListActivity.class));
    }
}
