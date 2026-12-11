package com.example.emergencylink.presentation.view;

import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.AdapterView;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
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
    private final ArrayList<Integer> selectedUnitIds = new ArrayList<>();   // everything the user ticked
    private List<Unit> availableUnits = new ArrayList<>();                  // units offered for the current type

    @Override
    //Creates the add incident page
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Check whether an incident ID was passed from IncidentsActivity.
        incidentId = getIntent().getIntExtra("INCIDENT_ID", -1);
        viewModel = getViewModel();
        setContentView(R.layout.activity_incident_creation);
        SystemBarInsets.applyTo(findViewById(R.id.incidentRoot));
        views = new IncidentCreationViewInitializer(this);

        TextView heading = findViewById(R.id.incidentHeading);

        if (incidentId == -1) {
            setTitle("Create Incident");
            heading.setText("Create Incident");
            views.getSubmitButton().setText("Create Incident");
        } else {
            setTitle("Edit Incident");
            heading.setText("Edit Incident");   // the heading now follows the mode
            views.getSubmitButton().setText("Save Changes");
        }

        if (incidentId != -1) {
            editingIncident = viewModel.getIncidentById(incidentId);

            if (editingIncident != null) {
                views.populateTextFields(editingIncident);
                views.populateDropdowns(editingIncident);
                selectedUnitIds.addAll(editingIncident.getAssignedUnits());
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
                    updateUnitOptions(IncidentType.values()[position - 1]);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        views.getSubmitButton().setOnClickListener(view -> submitIncident());

        // route back to the screen that opened this one (incident list or queue)
        views.getCancelButton().setOnClickListener(view -> finish());
        views.getSelectUnitsButton().setOnClickListener(v -> showUnitPicker());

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
     * Loads the units that can be offered for an incident of this type and refreshes the button.
     * @param type the selected incident type
     */
    private void updateUnitOptions(IncidentType type) {
        // editingIncident is null in create mode, so this works for both.
        availableUnits = viewModel.getAvailableUnits(type, editingIncident);
        refreshUnitsButton();
    }

    /**
     * Returns the offered units the user has ticked. Ticks for units of another type are kept
     * but ignored, so switching the type back restores them.
     * @return the chosen units
     */
    private List<Unit> getChosenUnits() {
        List<Unit> chosen = new ArrayList<>();
        for (Unit unit : availableUnits) {
            if (selectedUnitIds.contains(unit.getId())) chosen.add(unit);
        }
        return chosen;
    }

    /** Shows the chosen unit names on the button, or "Select units..." when none are chosen. */
    private void refreshUnitsButton() {
        List<String> names = new ArrayList<>();
        for (Unit unit : getChosenUnits()) names.add(unit.getUnitName());
        views.getSelectUnitsButton().setText(
                names.isEmpty() ? getString(R.string.select_units) : "Units: " + String.join(", ", names));
    }

    /** Opens a dialog with a tick box for each offered unit. */
    private void showUnitPicker() {
        // The unit list depends on the type, so a type has to be chosen first.
        if (views.getIncidentTypeSpinner().getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Select an incident type first.", Toast.LENGTH_LONG).show();
            return;
        }
        if (availableUnits.isEmpty()) {
            Toast.makeText(this, "No units available.", Toast.LENGTH_LONG).show();
            return;
        }
        String[] names = new String[availableUnits.size()];
        boolean[] checked = new boolean[availableUnits.size()];
        for (int i = 0; i < names.length; i++) {
            Unit unit = availableUnits.get(i);
            names[i] = unit.getUnitName() + " (" + unit.getAssignedResponders().size() + " responders)";
            checked[i] = selectedUnitIds.contains(unit.getId());
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.select_units)
                .setMultiChoiceItems(names, checked, (dialog, which, isChecked) -> checked[which] = isChecked)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    for (int i = 0; i < checked.length; i++) {
                        Integer unitId = availableUnits.get(i).getId();
                        selectedUnitIds.remove(unitId);
                        if (checked[i]) selectedUnitIds.add(unitId);
                    }
                    refreshUnitsButton();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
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
        List<Unit> selectedUnits = getChosenUnits();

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
                    selectedUnits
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
                    selectedUnits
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
