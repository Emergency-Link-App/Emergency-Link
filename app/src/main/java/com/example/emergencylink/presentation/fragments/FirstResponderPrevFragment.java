package com.example.emergencylink.presentation.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.presentation.styles.IncidentStyles;
import com.example.emergencylink.presentation.viewModels.FirstResponderPrevViewModel;

public class FirstResponderPrevFragment extends Fragment {

    //inflate the fragment. at this stage of the life cycle you are jost attaching the host to te fragment mainly
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_first_responder_preview, container, false);
    }

    // this is called after the views are created and visible.
    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        //fetch incident ID if page arguments are not null otherwise pass 0
        final int incidentId = (getArguments() != null) ? getArguments().getInt(SessionToken.KEY) : Incident.NEW_ID;

        //set up view model
        FirstResponderPrevViewModel viewModel = new ViewModelProvider(this, ViewModelProvider.Factory.from(FirstResponderPrevViewModel.initializer))
                .get(FirstResponderPrevViewModel.class);

        //TODO display null incident view (doesnt break anything though)
        TextView title = view.findViewById(R.id.fr_title);
        TextView type = view.findViewById(R.id.fr_type);
        TextView location = view.findViewById(R.id.fr_location);
        TextView status = view.findViewById(R.id.fr_status);
        TextView priority = view.findViewById(R.id.fr_priority);
        TextView description = view.findViewById(R.id.fr_description);
        TextView created = view.findViewById(R.id.fr_created);
        TextView updated = view.findViewById(R.id.fr_updated);
        Button refreshButton = view.findViewById(R.id.fr_refresh_button);

        /*
        TODO implement this
        TextView assignedTo = findViewById(R.id.fr_assignedTo);
        TextView errorMsg = findViewById(R.id.fr_errorMsg);
        */

        //holds page views
        PageViews views = new PageViews(title, type, location, status, priority, description, created, updated);

        //populate page
        refreshPage(incidentId, viewModel, views);

        //refresh page data when you click refresh button
        refreshButton.setOnClickListener(v -> refreshPage(incidentId, viewModel, views));
    }

    /**
     * Repopulate the page data
     * @param incidentId being previewed
     * @param viewModel first responder view model
     * @param pageViews text field to be populated
     */
    private void refreshPage(int incidentId, FirstResponderPrevViewModel viewModel, PageViews pageViews){

        Incident incident = viewModel.fetchIncident(incidentId);

        //TODO do something when there is no assigned incident
        if(incident != null) {

            //feed incident data to view observers
            viewModel.inflateData(incident);

            // observe for changes to title
            viewModel.getTitle().observe(getViewLifecycleOwner(), pageViews.title::setText);

            // observe for changes to type
            viewModel.getType().observe(getViewLifecycleOwner(), incidentType -> pageViews.type.setText(incidentType.getDisplayValue()));

            // observe for changes to location
            viewModel.getLocation().observe(getViewLifecycleOwner(), pageViews.location::setText);

            // observe for changes to status
            viewModel.getStatus().observe(getViewLifecycleOwner(), incidentStatus -> pageViews.status.setText(incidentStatus.getDisplayValue()));

            // observe for changes to priority
            viewModel.getPriority().observe(getViewLifecycleOwner(), incidentPriority -> {
                pageViews.priority.setText(incidentPriority.getDisplayValue());
                IncidentStyles.StylePriority(pageViews.priority, incident.getPriority());   //style priority
            });

            // observe for changes to assignedTo
            viewModel.getDescription().observe(getViewLifecycleOwner(), pageViews.description::setText);

            //observe for changes to creates
            viewModel.getCreated().observe(getViewLifecycleOwner(), instant -> {
                if (instant != null) pageViews.created.setText(instant.toString());
            });

            //observe for changes to updated
            viewModel.getUpdated().observe(getViewLifecycleOwner(), instant -> {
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