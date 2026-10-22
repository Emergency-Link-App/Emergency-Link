package com.example.emergencylink.presentation.view;

import android.app.Activity;
import android.widget.Button;

import com.example.emergencylink.R;
import com.example.emergencylink.presentation.controller.IncidentViewController;

public class MainViewInitializer {
    //Connecting controller and view
    public MainViewInitializer(Activity activity) {
        Button createButton =
                activity.findViewById(R.id.btnCreateIncident);

        new IncidentViewController(createButton);
    }
}
