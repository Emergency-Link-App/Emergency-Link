package com.example.emergencylink.presentation.view;

import android.app.Activity;
import android.widget.Button;

import com.example.emergencylink.R;
import com.example.emergencylink.presentation.controller.MainViewController;

public class MainViewInitializer {
    //Connecting controller and view
    public MainViewInitializer(Activity activity) {
        // Find the Create Incident button in the main screen layout.
        Button createButton =
                activity.findViewById(R.id.btnCreateIncident);

        // Delegate the button's navigation behavior to the main controller.
        new MainViewController(activity, createButton);
    }
}
