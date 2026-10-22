package com.example.emergencylink.presentation.view;

import android.app.Activity;
import android.os.Bundle;

import com.example.emergencylink.R;

public class IncidentCreationActivity extends Activity {
    @Override
    //Creates the add incident page
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_incident_creation);
        new IncidentCreationViewInitializer(this);
    }
}
