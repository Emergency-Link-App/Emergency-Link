package com.example.emergencylink.presentation.view;

import android.app.Activity;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.DisplayableEnum;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.presentation.view.FirstResponderAdapter;

import java.util.ArrayList;
import java.util.List;

public class UnitCreationViewInitializer {
    private final Activity activity;
    private final Spinner unitTypeSpinner;
    private final EditText nameInput;
    private final EditText locationInput;
    private final Button submitButton;
    private final Button cancelButton;
    private final ImageButton deleteButton;

    private final RecyclerView respondersRecyclerView;
    private final FirstResponderAdapter responderAdapter;

    public UnitCreationViewInitializer(Activity activity) {
        this.activity = activity;

        // Configure the unit type dropdown.
        setupDropdowns();
        unitTypeSpinner = activity.findViewById(R.id.spinnerUnitType);
        nameInput = activity.findViewById(R.id.editTextUnitName);
        locationInput = activity.findViewById(R.id.editTextUnitLocation);

        submitButton = activity.findViewById(R.id.btnSubmitUnit);
        cancelButton = activity.findViewById(R.id.btnUnitBack);
        deleteButton = activity.findViewById(R.id.btnDeleteUnit);

        // Configure the first responders RecyclerView.
        respondersRecyclerView = activity.findViewById(R.id.recyclerViewFirstResponders);

        respondersRecyclerView.setLayoutManager(new LinearLayoutManager(activity));
        responderAdapter = new FirstResponderAdapter();
        respondersRecyclerView.setAdapter(responderAdapter);
    }

    // ========================================
    // GETTERS
    // ========================================
    public Spinner getUnitTypeSpinner() {return this.unitTypeSpinner;}
    public EditText getNameInput() {return nameInput;}
    public EditText getLocationInput() {return locationInput;}
    public Button getSubmitButton() {return submitButton;}
    public Button getCancelButton() {return cancelButton;}
    public ImageButton getDeleteButton() {return deleteButton;}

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
            DisplayableEnum[] values) {
        Spinner spinner = activity.findViewById(spinnerId);

        String[] options = new String[values.length + 1];

        options[0] = "Select...";

        for (int i = 0; i < values.length; i++) {
            options[i + 1] = values[i].getDisplayValue();
        }

        setSpinnerAdapter(spinner, options);
    }

    // ========================================
    // FIRST RESPONDERS
    // ========================================

    public void setResponderOptions(List<User> responders) {
        responderAdapter.setResponders(responders);
    }

    public void setSelectedResponders(List<User> responders) {
        responderAdapter.setSelectedResponders(responders);
    }

    public List<User> getSelectedResponders() {
        return responderAdapter.getSelectedResponders();
    }

    // ========================================
    // SPINNER HELPERS
    // ========================================

    private void setSpinnerAdapter(
            Spinner spinner,
            String[] options) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                activity,
                android.R.layout.simple_spinner_item,
                options
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinner.setAdapter(adapter);
    }

    private int getEnumPosition(
            DisplayableEnum[] values,
            DisplayableEnum selectedValue) {

        if (selectedValue == null) {
            return 0;
        }

        for (int i = 0; i < values.length; i++) {
            if (values[i] == selectedValue) {
                return i + 1;
            }
        }

        return 0;
    }
}
