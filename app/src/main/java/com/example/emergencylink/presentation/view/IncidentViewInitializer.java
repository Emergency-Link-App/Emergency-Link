package com.example.emergencylink.presentation.view;

import android.app.Activity;
import android.widget.Button;

import com.example.emergencylink.R;
import com.example.emergencylink.presentation.controller.IncidentViewController;

public class IncidentViewInitializer {
    //Connecting controller and view
    public IncidentViewInitializer(Activity activity) {
        Button createButton =
                activity.findViewById(R.id.btnCreateIncident);

        new IncidentViewController(createButton);
    }
}
