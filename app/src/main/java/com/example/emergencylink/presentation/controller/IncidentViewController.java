package com.example.emergencylink.presentation.controller;

import android.view.View;
import android.widget.Button;

public class IncidentViewController {

    //Controller listener
    public IncidentViewController(Button incidentAddButton) {
        incidentAddButton.setOnClickListener(this::onCreateIncidentClicked);
    }

    private void onCreateIncidentClicked(View view) {
        // Handle the Create Incident action.
    }
}
