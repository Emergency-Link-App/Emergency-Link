package com.example.emergencylink.presentation.controller;

import android.content.Intent;
import android.view.View;
import android.widget.Button;

import com.example.emergencylink.presentation.view.IncidentCreationActivity;

public class IncidentViewController {

    //Controller listener
    public IncidentViewController(Button incidentAddButton) {
        incidentAddButton.setOnClickListener(this::onCreateIncidentClicked);
    }

    private void onCreateIncidentClicked(View view) {
        // Handle the Create Incident action.
        Intent intent = new Intent(
                view.getContext(),
                IncidentCreationActivity.class
        );

        view.getContext().startActivity(intent); //change pages
    }
}
