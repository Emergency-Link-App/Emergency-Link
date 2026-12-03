package com.example.emergencylink.presentation.view;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.AdapterView;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.activity.ComponentActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.presentation.components.AutoCompleteAdapter;
import com.example.emergencylink.presentation.components.SystemBarInsets;
import com.example.emergencylink.presentation.components.UnitOption;
import com.example.emergencylink.presentation.viewModels.IncidentCreationResult;
import com.example.emergencylink.presentation.viewModels.IncidentCreationViewModel;

import java.util.ArrayList;
import java.util.List;

/**
 * activity represents the page for incident creation
 */
public class IncidentCreationActivity extends ComponentActivity {
    private IncidentCreationViewModel viewModel;
    private IncidentCreationViewInitializer views;

    // -1 means create mode; any valid incident ID means edit mode.
    private int incidentId = -1;
    private Incident editingIncident;
    @Override
    //Creates the add incident page
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Check whether an incident ID was passed from MainActivity.
        incidentId = getIntent().getIntExtra("INCIDENT_ID", -1);
        viewModel = getViewModel();
        setContentView(R.layout.activity_incident_creation);
        SystemBarInsets.applyTo(findViewById(R.id.incidentRoot));
        views = new IncidentCreationViewInitializer(this);

        if (incidentId == -1) {
            setTitle("Create Incident");
            views.getSubmitButton().setText("Create Incident");
        } else {
            setTitle("Edit Incident");
            views.getSubmitButton().setText("Save Changes");
        }

        if (incidentId != -1) {
            editingIncident = viewModel.getIncidentById(incidentId);

            if (editingIncident != null) {
                views.populateTextFields(editingIncident);
                views.populateDropdowns(editingIncident);
            } else {
                Toast.makeText(
                        this,
                        "Incident not found.",
                        Toast.LENGTH_LONG
                ).show();

                finish();
                return;
            }
        }
        if (incidentId != -1) {
            views.getDeleteButton().setVisibility(View.VISIBLE);
            views.getDeleteButton().setOnClickListener(v -> confirmDelete());
        }

        views.getIncidentTypeSpinner().setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long id) {
                if (position > 0) {
                    updateUnitSpinner(IncidentType.values()[position - 1]);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        views.getSubmitButton().setOnClickListener(view -> submitIncident());

        // route back to main activity
        views.getCancelButton().setOnClickListener(view -> {
            Intent mainActivity = new Intent(this, MainActivity.class);
            startActivity(mainActivity);
            finish();
        });

        //setup autocomplete
        AutoCompleteTextView autoCompleteTextView = findViewById(R.id.editTextIncidentLocation);
        autoCompleteTextView.setAdapter(new AutoCompleteAdapter(this, android.R.layout.simple_dropdown_item_1line,
                getViewModel().getAddressService()));
    }
    private void confirmDelete() {
        EditText passwordInput = new EditText(this);
        passwordInput.setHint("Password");
        passwordInput.setInputType(
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        // Wrap the field so it has side padding inside the dialog.
        FrameLayout container = new FrameLayout(this);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        container.setPadding(pad, pad / 2, pad, 0);
        container.addView(passwordInput);

        new AlertDialog.Builder(this)
                .setTitle("Confirm delete")
                .setMessage("Enter your password to delete this incident. This cannot be undone.")
                .setView(container)
                .setPositiveButton("Delete", (dialog, which) -> {
                    String error = viewModel.deleteIncident(
                            incidentId, passwordInput.getText().toString());
                    if (error == null) {
                        Toast.makeText(this, "Incident deleted.", Toast.LENGTH_LONG).show();
                        finish();
                    } else {
                        Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Fills the unit dropdown for the chosen incident type.
     * @param type the incident type
     */
    private void updateUnitSpinner(IncidentType type) {
        // editingIncident is null in create mode, so this works for both.
        List<Unit> units = viewModel.getAvailableUnits(type, editingIncident);

        List<UnitOption> options = new ArrayList<>();
        for (Unit unit : units) {
            options.add(new UnitOption(unit));
        }
        views.setUnitOptions(options);

        // When editing, pick the incident's unit again (it stays in the list when the type matches).
        if (editingIncident != null && editingIncident.getAssignedUnitId() != Incident.NO_UNIT) {
            for (int i = 0; i < options.size(); i++) {
                if (options.get(i).getUnit().getId() == editingIncident.getAssignedUnitId()) {
                    views.getUnitSpinner().setSelection(i + 1);   // 0 = "Select unit"
                    break;
                }
            }
        }
    }

    //getter for view model
    private IncidentCreationViewModel getViewModel(){
        return new ViewModelProvider(
                this,
                ViewModelProvider.Factory.from(IncidentCreationViewModel.initializer)
        ).get(IncidentCreationViewModel.class);

    }

    /**
     * submit the incident to persistence
     */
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

        //Mapping back to enums
        IncidentType type = typePosition == 0
                ? null
                : IncidentType.values()[typePosition - 1];

        IncidentStatus status = statusPosition == 0
                ? null
                : IncidentStatus.values()[statusPosition - 1];

        IncidentPriority priority = priorityPosition == 0
                ? null
                : IncidentPriority.values()[priorityPosition - 1];

        // getting assigned unit
        UnitOption selectedOption = (UnitOption) views.getUnitSpinner().getSelectedItem();
        Unit selectedUnit = selectedOption == null ? null : selectedOption.getUnit();

        // 3. Asking the ViewModel to create the incident.
        IncidentCreationResult result;

        if (incidentId == -1) {
            // Create a new incident.
            result = viewModel.createIncident(
                    title,
                    location,
                    description,
                    status,
                    type,
                    priority,
                    selectedUnit
            );
        } else {
            // Update the existing incident.
            result = viewModel.updateIncident(
                    incidentId,
                    title,
                    location,
                    description,
                    status,
                    type,
                    priority,
                    selectedUnit
            );
        }

        if (result.isSuccessful()) {
            Incident savedIncident = result.getIncident();

            String message = (incidentId == -1)
                    ? "Incident created successfully. ID: " + savedIncident.getId()
                    : "Incident updated successfully. ID: " + savedIncident.getId();

            Toast.makeText(this, message, Toast.LENGTH_LONG).show();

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
