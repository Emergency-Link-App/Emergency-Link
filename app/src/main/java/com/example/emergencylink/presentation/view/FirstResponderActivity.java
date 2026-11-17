package com.example.emergencylink.presentation.view;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.ComponentActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.presentation.viewModels.FirstResponderViewModel;

public class FirstResponderActivity extends ComponentActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_first_responder);

        TextView title = findViewById(R.id.fr_title);
        TextView type = findViewById(R.id.fr_type);
        TextView location = findViewById(R.id.fr_location);
        TextView status = findViewById(R.id.fr_status);
        TextView priority = findViewById(R.id.fr_priority);
        TextView description = findViewById(R.id.fr_description);
        TextView created = findViewById(R.id.fr_created);
        TextView updated = findViewById(R.id.fr_updated);

        //TODO implement this
        //TextView assignedTo = findViewById(R.id.fr_assignedTo);
        //TextView errorMsg = findViewById(R.id.fr_errorMsg);

        FirstResponderViewModel viewModel = new ViewModelProvider(this, ViewModelProvider.Factory.from(FirstResponderViewModel.initializer))
                .get(FirstResponderViewModel.class);

        //fetch the latest incident
        Incident incident = viewModel.fetchLatestIncident();

        //TODO do something when there is no assigned incident
        if(incident != null) {

            //feed incident data to view observers
            viewModel.inflateData(incident);

            // observe for changes to title
            viewModel.getTitle().observe(this, title::setText);

            // observe for changes to type
            viewModel.getType().observe(this, incidentType -> type.setText(incidentType.getDisplayValue()));

            // observe for changes to location
            viewModel.getLocation().observe(this, location::setText);

            // observe for changes to status
            viewModel.getStatus().observe(this, incidentStatus -> status.setText(incidentStatus.getDisplayValue()));

            // observe for changes to priority
            viewModel.getPriority().observe(this, incidentPriority -> priority.setText(incidentPriority.getDisplayValue()));

            // observe for changes to assignedTo
            viewModel.getDescription().observe(this, description::setText);

            //observe for changes to creates
            viewModel.getCreated().observe(this, instant -> {
                if(instant != null) created.setText(instant.toString());
            });

            //observe for changes to updated
            viewModel.getUpdated().observe(this, instant -> {
                if(instant != null) updated.setText(instant.toString());
            });
        }

    }
}