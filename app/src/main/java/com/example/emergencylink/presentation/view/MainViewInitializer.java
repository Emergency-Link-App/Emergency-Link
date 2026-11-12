package com.example.emergencylink.presentation.view;

import android.app.Activity;
import android.widget.Button;

import com.example.emergencylink.R;


public class MainViewInitializer {

    // The Create Incident button on the main screen.
    private final Button createButton;
    // The View First Responders button on the main screen.
    private final Button viewRespondersButton;

    // Receives the Activity whose views need to be initialized.
    public MainViewInitializer(Activity activity) {
        // Find the Create Incident button in the main screen layout.
        createButton = activity.findViewById(R.id.btnCreateIncident);
        viewRespondersButton = activity.findViewById(R.id.btnViewResponders);
    }

    // Gives the Activity access to the button so it can attach behavior.
    public Button getCreateButton() {
        return createButton;
    }
    public Button getViewRespondersButton() {
        return viewRespondersButton;
    }
}