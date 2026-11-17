package com.example.emergencylink.presentation.view;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.presentation.viewModels.FirstResponderViewModel;

public class FirstResponderActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_first_responder);

        FirstResponderViewModel viewModel = new ViewModelProvider(this, ViewModelProvider.Factory.from(FirstResponderViewModel.initializer))
                .get(FirstResponderViewModel.class);

        //fetch the latest incident
        Incident incident = viewModel.fetchLatestIncident();

        //TODO do something when there is no assigned incident
        if(incident != null) viewModel.inflateData(incident);

        // observe for changes in the validity of the title
        viewModel.getTitle().observe(this, newIsValid -> {

            // style the username field depending on state
        });

        // observe for changes in the validity of the type
        viewModel.getType().observe(this, newIsValid -> {

            //do something when validity of password changes
        });

        // observe for changes in the validity of the location
        viewModel.getLocation().observe(this, newIsValid -> {

            //do something when validity of password changes
        });

        // observe for changes in the validity of the status
        viewModel.getStatus().observe(this, newIsValid -> {

            //do something when validity of password changes
        });

        // observe for changes in the validity of the priority
        viewModel.getPriority().observe(this, newIsValid -> {

            //do something when validity of password changes
        });

        // observe for changes in the validity of the assignedTo
        viewModel.getAssignedTo().observe(this, newIsValid -> {

            //do something when validity of password changes
        });

        // observe for changes in the validity of the description
        viewModel.getDescription().observe(this, newIsValid -> {

            //do something when validity of password changes
        });

    }
}