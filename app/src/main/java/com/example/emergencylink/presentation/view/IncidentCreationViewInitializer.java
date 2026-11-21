package com.example.emergencylink.presentation.view;

// Activity represents the current Android screen and allows us
// to access UI elements defined in its layout.
import android.app.Activity;

// ArrayAdapter connects an array of Strings to a Spinner dropdown.
import android.widget.ArrayAdapter;
import android.widget.ImageButton;

// Spinner is Android's dropdown UI component.

import android.widget.Spinner;
import com.example.emergencylink.R;
import com.example.emergencylink.objects.DisplayableEnum;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.presentation.components.ResponderOption;

import java.util.ArrayList;
import java.util.List;

//For submit button
import android.widget.Button;
import android.widget.EditText;
public class IncidentCreationViewInitializer {

    // Stores the Activity so we can find and configure its UI elements.
    private final Activity activity;
    private final Spinner incidentTypeSpinner;
    private final Spinner respondersSpinner;
    private final EditText titleInput;
    private final EditText locationInput;
    private final EditText descriptionInput;
    private final Spinner incidentStatusSpinner;
    private final Spinner incidentPrioritySpinner;
    private final Button submitButton;
    private final Button cancelButton;
    private final ImageButton deleteButton;

    // Receives the Activity whose dropdowns need to be initialized.
    public IncidentCreationViewInitializer(Activity activity) {
        this.activity = activity;


        incidentTypeSpinner = activity.findViewById(R.id.spinnerIncidentType);
        respondersSpinner = activity.findViewById(R.id.spinnerFirstResponder);

        titleInput = activity.findViewById(R.id.editTextIncidentTitle);
        locationInput = activity.findViewById(R.id.editTextIncidentLocation);
        descriptionInput = activity.findViewById(R.id.editTextIncidentDescription);

        incidentStatusSpinner = activity.findViewById(R.id.spinnerIncidentStatus);
        incidentPrioritySpinner = activity.findViewById(R.id.spinnerIncidentPriority);

        submitButton = activity.findViewById(R.id.btnSubmitIncident);
        cancelButton = activity.findViewById(R.id.btnIncidentBack);
        deleteButton = activity.findViewById(R.id.btnDeleteIncident);
        // Configure the dropdowns when this initializer is created.
        setupDropdowns();
    }

    //========================================
    //GETTERS
    //========================================
    public Spinner getIncidentTypeSpinner(){return incidentTypeSpinner;}
    public Spinner getRespondersSpinner(){return respondersSpinner;}
    public EditText getTitleInput() {return titleInput;}
    public EditText getLocationInput() {return locationInput;}
    public EditText getDescriptionInput() {return descriptionInput;}
    public Spinner getIncidentStatusSpinner() {return incidentStatusSpinner;}
    public Spinner getIncidentPrioritySpinner() {return incidentPrioritySpinner;}
    public Button getSubmitButton() {return submitButton;}
    public Button getCancelButton() {return this.cancelButton;}
    public ImageButton getDeleteButton() {return deleteButton;}

    public void populateTextFields(Incident incident) {
        titleInput.setText(incident.getTitle());
        locationInput.setText(incident.getLocation());
        descriptionInput.setText(incident.getDescription());
    }

    public void populateDropdowns(Incident incident) {
        incidentTypeSpinner.setSelection(
                getEnumPosition(
                        IncidentType.values(),
                        incident.getType()
                )
        );

        incidentStatusSpinner.setSelection(
                getEnumPosition(
                        IncidentStatus.values(),
                        incident.getStatus()
                )
        );

        incidentPrioritySpinner.setSelection(
                getEnumPosition(
                        IncidentPriority.values(),
                        incident.getPriority()
                )
        );
    }
    // Sets up all dropdowns on the incident creation screen.
    private void setupDropdowns() {

        // Populate the Type dropdown using all IncidentType enum values.
        setupSpinner(
                R.id.spinnerIncidentType,
                IncidentType.values()
        );

        // Populate the Status dropdown using all IncidentStatus enum values.
        setupSpinner(
                R.id.spinnerIncidentStatus,
                IncidentStatus.values()
        );

        // Populate the Priority dropdown using all IncidentPriority enum values.
        setupSpinner(
                R.id.spinnerIncidentPriority,
                IncidentPriority.values()
        );


    }



    // Sets up a Spinner using values that implement DisplayableEnum.
    // This allows different enum types to provide their own display strings.
    private void setupSpinner(
            int spinnerId,
            DisplayableEnum[] values
    ) {
        // Find the Spinner in the Activity's layout using its resource ID.
        Spinner spinner = activity.findViewById(spinnerId);

        // Create an array with one extra position for the selection prompt.
        String[] options = new String[values.length + 1];

        // Add a prompt as the first option in the dropdown.
        options[0] = "Select...";

        // Use each enum's custom display value instead of its constant name.
        // For example, IN_PROGRESS can be displayed as "In Progress".
        for (int i = 0; i < values.length; i++) {
            options[i + 1] = values[i].getDisplayValue();
        }

        // Attach the prepared options to the Spinner.
        setSpinnerAdapter(spinner, options);
    }

    public void setResponderOptions(List<ResponderOption> responders){
        List<ResponderOption> options = new ArrayList<>();
        options.add(new ResponderOption(activity.getString(R.string.select_responder)));
        options.addAll(responders);
        setSpinnerAdapter(respondersSpinner, options);
    }
    // Creates and attaches an ArrayAdapter to display options in a Spinner.
    private void setSpinnerAdapter(
            Spinner spinner,
            String[] options
    ) {
        // Creates an adapter that converts the String array into dropdown items.
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                activity,

                // Layout used to display the currently selected item.
                android.R.layout.simple_spinner_item,

                // The options that the Spinner will display.
                options
        );

        // Setting the layout used to display items when the dropdown is expanded.
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        // Attaching the adapter so the Spinner can display the options.
        spinner.setAdapter(adapter);
    }
    private <T> void setSpinnerAdapter(Spinner spinner, List<T> options){
        ArrayAdapter<T> adapter = new ArrayAdapter<>(
                activity,
                android.R.layout.simple_spinner_item,
                options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private int getEnumPosition(
            DisplayableEnum[] values,
            DisplayableEnum selectedValue) {

        if (selectedValue == null) {
            return 0; // "Select..."
        }

        for (int i = 0; i < values.length; i++) {
            if (values[i] == selectedValue) {
                return i + 1;
            }
        }

        return 0;
    }

}