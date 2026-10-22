package com.example.emergencylink.presentation.view;

import android.app.Activity;
import android.content.Intent;
import android.widget.Button;

import com.example.emergencylink.R;


public class MainViewInitializer {

    // The Create Incident button on the main screen.
    private final Button createButton;

    // Receives the Activity whose views need to be initialized.
    public MainViewInitializer(Activity activity) {
        // Find the Create Incident button in the main screen layout.
        createButton = activity.findViewById(R.id.btnCreateIncident);
    }

    // Gives the Activity access to the button so it can attach behavior.
    public Button getCreateButton() {
        return createButton;
    }
}