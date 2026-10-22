package com.example.emergencylink.presentation.view;

// Activity represents the current Android screen and allows us
// to access UI elements defined in its layout.
import android.app.Activity;

// ArrayAdapter connects an array of Strings to a Spinner dropdown.
import android.widget.ArrayAdapter;

// Spinner is Android's dropdown UI component.
import android.widget.Spinner;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.DisplayableEnum;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;

public class IncidentCreationViewInitializer {

    // Stores the Activity so we can find and configure its UI elements.
    private final Activity activity;

    // Receives the Activity whose dropdowns need to be initialized.
    public IncidentCreationViewInitializer(Activity activity) {
        this.activity = activity;

        // Configure the dropdowns when this initializer is created.
        setupDropdowns();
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

        // For now, display a placeholder until actual first responders are loaded.
        setupSpinner(
                R.id.spinnerFirstResponder,
                new String[]{"Select First Responder"}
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

    // Overloaded method for setting up a Spinner using String options.
    // This is useful for placeholders.
    private void setupSpinner(int spinnerId, String[] options) {

        // Find the Spinner in the Activity's layout.
        Spinner spinner = activity.findViewById(spinnerId);

        // Attach the supplied String options to the Spinner.
        setSpinnerAdapter(spinner, options);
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
}