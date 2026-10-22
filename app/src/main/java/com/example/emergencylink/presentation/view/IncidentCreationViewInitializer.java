package com.example.emergencylink.presentation.view;

// Activity represents the current Android screen.
import android.app.Activity;

// ArrayAdapter connects a list of values to a Spinner dropdown.
import android.widget.ArrayAdapter;

// Spinner is Android's dropdown UI component.
import android.widget.Spinner;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;

public class IncidentCreationViewInitializer {

    // Stores the Activity so we can find UI elements and configure them.
    private final Activity activity;

    // Receives the Activity whose dropdowns we want to initialize.
    public IncidentCreationViewInitializer(Activity activity) {
        this.activity = activity;

        // Configure all dropdowns as soon as the initializer is created.
        setupDropdowns();
    }

    // Sets up the options displayed in each dropdown.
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

        // For now, First Responder is just a placeholder.
        setupSpinner(
                R.id.spinnerFirstResponder,
                new String[]{"Select First Responders"}
        );
    }

    // This version accepts an array of enum values.
    // Enum<?> means the array can contain values from any enum type.
    private void setupSpinner(int spinnerId, Enum<?>[] values) {

        // Find the Spinner in the XML layout using its resource ID.
        Spinner spinner = activity.findViewById(spinnerId);

        // Create an array with one extra position for the prompt
        // displayed before the actual enum options.
        String[] options = new String[values.length + 1];

        // The first option prompts the user to make a selection.
        options[0] = "Select...";

        // Convert each enum value to its name as a String.
        // For example: LOW becomes "LOW", and IN_PROGRESS
        // becomes "IN_PROGRESS".
        for (int i = 0; i < values.length; i++) {
            options[i + 1] = toDisplayString(values[i].name());
        }

        // Connect the resulting String array to the Spinner.
        setSpinnerAdapter(spinner, options);
    }

    // Overloaded method: this version accepts an array of Strings
    // instead of an array of enum values. Because of the placeholder for now.
    private void setupSpinner(int spinnerId, String[] options) {

        // Find the Spinner in the XML layout.
        Spinner spinner = activity.findViewById(spinnerId);

        // Attach the supplied String options to the Spinner.
        setSpinnerAdapter(spinner, options);
    }

    // Creates and attaches an ArrayAdapter to a Spinner.
    // This shared method avoids repeating the adapter setup code.
    private void setSpinnerAdapter(Spinner spinner, String[] options) {

        // The adapter converts the String array into dropdown items.
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                activity,

                // Layout used to display the currently selected item.
                android.R.layout.simple_spinner_item,

                // The options that the Spinner will display.
                options
        );

        // Choose the layout used for the expanded dropdown list.
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        // Attach the adapter so the Spinner can display its options.
        spinner.setAdapter(adapter);
    }

    // Converts enum names into readable strings.
    private String toDisplayString(String value) {
        String[] words = value.toLowerCase().split("_");
        StringBuilder result = new StringBuilder();

        for (String word : words) {
            if (result.length() > 0) {
                result.append(" ");
            }

            result.append(
                    Character.toUpperCase(word.charAt(0))
            );

            result.append(word.substring(1));
        }

        return result.toString();
    }
}