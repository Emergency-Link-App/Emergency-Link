package com.example.emergencylink.presentation.controller;

import android.app.Activity;
import android.content.Intent;
import android.widget.Button;

import com.example.emergencylink.presentation.view.IncidentCreationActivity;

//Main view is responsible for switching its screen
public class MainViewController {

    // Stores the Activity so this controller can navigate to other screens.
    private final Activity activity;

    // Receives the current Activity and the Create Incident button.
    public MainViewController(Activity activity, Button createButton) {
        this.activity = activity;

        // Connects the button to this controller's navigation handler.
        createButton.setOnClickListener(
                view -> showIncidentCreation()
        );
    }

    // Navigates from the main screen to the incident creation screen.
    private void showIncidentCreation() {
        Intent intent = new Intent(
                activity,
                IncidentCreationActivity.class
        );

        // Opens the incident creation screen.
        activity.startActivity(intent);
    }
}