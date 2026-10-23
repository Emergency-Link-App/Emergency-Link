package com.example.emergencylink.presentation.view;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Toast;

import androidx.activity.ComponentActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.FirstResponder;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.presentation.ResponderOption;
import com.example.emergencylink.presentation.viewModels.IncidentCreationResult;
import com.example.emergencylink.presentation.viewModels.IncidentCreationViewModel;

import java.util.ArrayList;
import java.util.List;

public class IncidentCreationActivity extends ComponentActivity {
    private IncidentCreationViewModel viewModel;
    private IncidentCreationViewInitializer views;
    @Override
    //Creates the add incident page
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = getViewModel();
        setContentView(R.layout.activity_incident_creation);
        views = new IncidentCreationViewInitializer(this);

        views.getIncidentTypeSpinner().setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long id) {
                if (position > 0) {
                    updateFirstRespondersSpinner(IncidentType.values()[position - 1]);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
        views.getSubmitButton().setOnClickListener(
                view -> submitIncident());


    }

    private void updateFirstRespondersSpinner(IncidentType type){
        List<User> users = viewModel.getFirstResponders(type);
        List<ResponderOption> options = new ArrayList<>();
        for (User user: users) {
            options.add(new ResponderOption((FirstResponder)user));
        }
        views.setResponderOptions(options);
    }

    private IncidentCreationViewModel getViewModel(){
        return new ViewModelProvider(
                this,
                ViewModelProvider.Factory.from(IncidentCreationViewModel.initializer)
        ).get(IncidentCreationViewModel.class);

    }

    private void submitIncident() {
        // 1. Reading the text fields.
        String title = views.getTitleInput()
                .getText().toString().trim();

        String location = views.getLocationInput()
                .getText().toString().trim();

        String description = views.getDescriptionInput()
                .getText().toString();

        // 2. Reading the dropdown selections.
        int typePosition =
                views.getIncidentTypeSpinner().getSelectedItemPosition();

        int statusPosition =
                views.getIncidentStatusSpinner().getSelectedItemPosition();

        int priorityPosition =
                views.getIncidentPrioritySpinner().getSelectedItemPosition();

        // Position 0 is the "Select..." placeholder. Checking if selected
        if (typePosition == 0
                || statusPosition == 0
                || priorityPosition == 0) {
            Toast.makeText(
                    this,
                    "Please select an incident type, status, and priority.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        //Mapping back to enums
        IncidentType type = IncidentType.values()[typePosition - 1];
        IncidentStatus status = IncidentStatus.values()[statusPosition - 1];
        IncidentPriority priority = IncidentPriority.values()[priorityPosition - 1];

        //getting assigned responder
        ResponderOption selectedOption =
                (ResponderOption) views.getRespondersSpinner()
                        .getSelectedItem();

        User selectedResponder =
                selectedOption == null
                        ? null
                        : selectedOption.getResponder();

        // 3. Asking the ViewModel to create the incident.
        IncidentCreationResult result = viewModel.createIncident(
                title, location, description, status, type, priority,selectedResponder
        );

        if (result.isSuccessful()) {
            Incident createdIncident = result.getIncident();

            Toast.makeText(
                    this,
                    "Incident created successfully. ID: " + createdIncident.getId(),
                    Toast.LENGTH_LONG
            ).show();

            finish();
        } else {
            Toast.makeText(
                    this,
                    result.getErrorMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}
