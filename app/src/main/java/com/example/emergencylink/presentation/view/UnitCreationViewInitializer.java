package com.example.emergencylink.presentation.view;

import android.app.Activity;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.DisplayableEnum;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.presentation.components.ResponderOption;

import java.util.ArrayList;
import java.util.List;

public class UnitCreationViewInitializer {
    private final Activity activity;
    private final Spinner unitTypeSpinner;
    private final Spinner respondersSpinner;
    private final EditText nameInput;
    private final EditText locationInput;
    private final Button submitButton;
    private final Button cancelButton;

    public UnitCreationViewInitializer(Activity activity) {
        this.activity = activity;

        // Configure the dropdowns when this initializer is created.
        setupDropdowns();
        unitTypeSpinner = activity.findViewById(R.id.spinnerUnitType);
        respondersSpinner = activity.findViewById(R.id.spinnerUnitFirstResponder);
        nameInput = activity.findViewById(R.id.editTextUnitName);
        locationInput = activity.findViewById(R.id.editTextUnitLocation);

        submitButton = activity.findViewById(R.id.btnSubmitUnit);
        cancelButton = activity.findViewById(R.id.btnUnitBack);
    }

    //========================================
    //GETTERS
    //========================================
    public Spinner getUnitTypeSpinner(){return unitTypeSpinner;}
    public Spinner getRespondersSpinner(){return respondersSpinner;}
    public EditText getNameInput() {return nameInput;}
    public EditText getLocationInput() {return locationInput;}
    public Button getSubmitButton() {return submitButton;}
    public Button getCancelButton() {return this.cancelButton;}

    public void populateTextFields(Unit unit) {
        nameInput.setText(unit.getUnitName());
        locationInput.setText(unit.getAssignedLocation());
    }

    public void populateDropdowns(Unit unit) {
        unitTypeSpinner.setSelection(
                getEnumPosition(
                        IncidentType.values(),
                        unit.getUnitType()
                )
        );

    }

    private void setupDropdowns() {

        // Populate the Type dropdown using all IncidentType enum values.
        setupSpinner(
                R.id.spinnerUnitType,
                IncidentType.values()
        );

    }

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
