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
//        TextView assignedTo = findViewById(R.id.fr_assignedTo); //TODO implement this and time stuff
        TextView description = findViewById(R.id.fr_description);
//        TextView errorMsg = findViewById(R.id.fr_errorMsg);

        FirstResponderViewModel viewModel = new ViewModelProvider(this, ViewModelProvider.Factory.from(FirstResponderViewModel.initializer))
                .get(FirstResponderViewModel.class);

        //fetch the latest incident
        Incident incident = viewModel.fetchLatestIncident();

        //TODO do something when there is no assigned incident
        if(incident != null) {

            //feed incident data to view observers
            viewModel.inflateData(incident);

            // observe for changes in the validity of the title
            viewModel.getTitle().observe(this, title::setText);

            // observe for changes in the validity of the type
            viewModel.getType().observe(this, i -> type.setText(i.getDisplayValue()));

            // observe for changes in the validity of the location
            viewModel.getLocation().observe(this, location::setText);

            // observe for changes in the validity of the status
            viewModel.getStatus().observe(this, i -> status.setText(i.getDisplayValue()));

            // observe for changes in the validity of the priority
            viewModel.getPriority().observe(this, i -> priority.setText(i.getDisplayValue()));

            // observe for changes in the validity of the assignedTo
            viewModel.getDescription().observe(this, description::setText);
        }

    }
}