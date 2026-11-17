package com.example.emergencylink.presentation.view;

import android.os.Bundle;
import android.widget.Button;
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
        Button refresh = findViewById(R.id.fr_refresh_button);

        //TODO implement this
        //TextView assignedTo = findViewById(R.id.fr_assignedTo);
        //TextView errorMsg = findViewById(R.id.fr_errorMsg);

        FirstResponderViewModel viewModel = new ViewModelProvider(this, ViewModelProvider.Factory.from(FirstResponderViewModel.initializer))
                .get(FirstResponderViewModel.class);

        //fetch the latest incident
        Incident incident = viewModel.fetchLatestIncident();

        PageViews views = new PageViews(title, type, location, status, priority, description, created, updated);

        //populate page
        refreshPage(incident, viewModel, views);

        //set on click listener for refresh button to refetch data
        refresh.setOnClickListener(view -> refreshPage(viewModel.fetchLatestIncident(), viewModel, views));
    }

    /**
     * Repopulate the page data
     * @param incident most recent incident if any
     * @param viewModel first responder view model
     * @param pageViews text field to be populated
     */
    private void refreshPage(Incident incident, FirstResponderViewModel viewModel, PageViews pageViews){
        //TODO do something when there is no assigned incident
        if(incident != null) {

            //feed incident data to view observers
            viewModel.inflateData(incident);

            // observe for changes to title
            viewModel.getTitle().observe(this, pageViews.title::setText);

            // observe for changes to type
            viewModel.getType().observe(this, incidentType -> pageViews.type.setText(incidentType.getDisplayValue()));

            // observe for changes to location
            viewModel.getLocation().observe(this, pageViews.location::setText);

            // observe for changes to status
            viewModel.getStatus().observe(this, incidentStatus -> pageViews.status.setText(incidentStatus.getDisplayValue()));

            // observe for changes to priority
            viewModel.getPriority().observe(this, incidentPriority -> pageViews.priority.setText(incidentPriority.getDisplayValue()));

            // observe for changes to assignedTo
            viewModel.getDescription().observe(this, pageViews.description::setText);

            //observe for changes to creates
            viewModel.getCreated().observe(this, instant -> {
                if (instant != null) pageViews.created.setText(instant.toString());
            });

            //observe for changes to updated
            viewModel.getUpdated().observe(this, instant -> {
                if (instant != null) pageViews.updated.setText(instant.toString());
            });
        }
    }

    /**
     * inner class to help parse data better
     */
    private static class PageViews {
        private final TextView title;
        private final TextView type;
        private final TextView location;
        private final TextView status;
        private final TextView priority;
        private final TextView description;
        private final TextView created;
        private final TextView updated;

        private PageViews(TextView title, TextView type, TextView location, TextView status, TextView priority, TextView description, TextView created, TextView updated) {
            this.title = title;
            this.type = type;
            this.location = location;
            this.status = status;
            this.priority = priority;
            this.description = description;
            this.created = created;
            this.updated = updated;
        }
    }
}