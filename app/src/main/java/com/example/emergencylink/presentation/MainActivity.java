package com.example.emergencylink.presentation;

import android.content.Intent;
import android.os.Bundle;
import android.app.Activity;
import android.view.View;

import com.example.emergencylink.R;
import com.example.emergencylink.presentation.view.IncidentCreationActivity;
import com.example.emergencylink.presentation.view.MainViewInitializer;

//Android calls onCreate() automatically when it launches MainActivity
public class MainActivity extends Activity{
    //calls the parent Activity implementation so Android can initialize the Activity properly.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //tells Android to display the UI defined in activity_main_view.xml
        setContentView(R.layout.activity_main_view);
        //Initialize MainView
        MainViewInitializer views = new MainViewInitializer(this);

        //Settings Listeners
        views.getCreateButton().setOnClickListener(view -> showIncidentCreation());
    }

    // Navigates from the main screen to the incident creation screen.
    private void showIncidentCreation() {
        Intent intent = new Intent(
                this,
                IncidentCreationActivity.class
        );

        // Opens the incident creation screen.
        this.startActivity(intent);
    }
}
