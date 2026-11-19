
package com.example.emergencylink.presentation.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.ComponentActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.presentation.MainActivity;
import com.example.emergencylink.presentation.components.ResponderOption;
import com.example.emergencylink.presentation.viewModels.UnitCreationResult;
import com.example.emergencylink.presentation.viewModels.UnitCreationViewModel;

import java.util.ArrayList;
import java.util.List;

public class UnitCreationActivity extends ComponentActivity {

    private UnitCreationViewModel viewModel;
    private UnitCreationViewInitializer views;

    // -1 means create mode; any valid unit ID means edit mode.
    private int unitId = -1;
    private Unit editingUnit;

    @Override
    // Creates the add unit page
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check whether a unit ID was passed from MainActivity.
        unitId = getIntent().getIntExtra("UNIT_ID", -1);
        viewModel = getViewModel();

        setContentView(R.layout.activity_unit_creation);
        views = new UnitCreationViewInitializer(this);

        if (unitId == -1) {
            setTitle("Create Unit");
            views.getSubmitButton().setText("Create Unit");

            // No responders are assigned to a newly created unit.
            displayAssignedResponders(null);

        } else {
            setTitle("Edit Unit");
            views.getSubmitButton().setText("Save Changes");

            editingUnit = viewModel.getUnitById(unitId);

            if (editingUnit != null) {
                views.populateTextFields(editingUnit);
                views.populateDropdowns(editingUnit);

                // Display all currently assigned responders.
                displayAssignedResponders(editingUnit);

            } else {
                Toast.makeText(
                        this,
                        "Unit not found.",
                        Toast.LENGTH_LONG
                ).show();

                finish();
                return;
            }
        }

        views.getUnitTypeSpinner().setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> adapterView,
                            View view,
                            int position,
                            long id) {

                        if (position > 0) {
                            updateFirstRespondersSpinner(
                                    IncidentType.values()[position - 1]
                            );
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> adapterView) {
                    }
                });

        views.getSubmitButton().setOnClickListener(view -> submitUnit());

        // Route back to main activity.
        views.getCancelButton().setOnClickListener(view -> {
            Intent mainActivity = new Intent(this, MainActivity.class);
            startActivity(mainActivity);
            finish();
        });
    }

    private void updateFirstRespondersSpinner(IncidentType type) {

        // editingUnit is null in create mode, so this works for both.
        List<User> users = viewModel.getFirstResponders(type, editingUnit);

        List<ResponderOption> options = new ArrayList<>();

        for (User user : users) {
            options.add(new ResponderOption(user));
        }

        views.setResponderOptions(options);

        // Restore the assigned responder only when the type matches the original.
        if (editingUnit != null && type == editingUnit.getUnitType()) {

            List<Integer> assignedIds = editingUnit.getAssignedResponders();

            if (!assignedIds.isEmpty()) {

                int assignedResponderId = assignedIds.get(0);

                for (int i = 0; i < options.size(); i++) {

                    User responder = options.get(i).getResponder();

                    if (responder != null
                            && responder.getId() == assignedResponderId) {

                        views.getRespondersSpinner().setSelection(i + 1);
                        break;
                    }
                }
            }
        }
    }

    private void displayAssignedResponders(Unit unit) {

        TextView assignedRespondersText =
                findViewById(R.id.textAssignedResponders);

        assignedRespondersText.setText(
                viewModel.getResponderNames(unit)
        );
    }

    private UnitCreationViewModel getViewModel() {
        return new ViewModelProvider(
                this,
                ViewModelProvider.Factory.from(
                        UnitCreationViewModel.initializer
                )
        ).get(UnitCreationViewModel.class);
    }

    private void submitUnit() {

        // 1. Reading the text fields.
        String name = views.getNameInput()
                .getText().toString().trim();

        String location = views.getLocationInput()
                .getText().toString().trim();

        // 2. Reading the dropdown selections.
        int typePosition =
                views.getUnitTypeSpinner().getSelectedItemPosition();

        // Mapping back to enums.
        IncidentType type = typePosition == 0
                ? null
                : IncidentType.values()[typePosition - 1];

        // Getting assigned responder.
        ResponderOption selectedOption =
                (ResponderOption) views.getRespondersSpinner()
                        .getSelectedItem();

        User selectedResponder = selectedOption == null
                ? null
                : selectedOption.getResponder();

        // 3. Asking the ViewModel to create or update the unit.
        UnitCreationResult result;

        if (unitId == -1) {

            result = viewModel.createUnit(
                    name,
                    type,
                    location,
                    selectedResponder
            );

        } else {

            result = viewModel.updateUnit(
                    unitId,
                    name,
                    type,
                    location,
                    selectedResponder
            );
        }

        if (result.isSuccessful()) {

            Unit savedUnit = result.getUnit();

            String message = (unitId == -1)
                    ? "Unit created successfully. ID: " + savedUnit.getId()
                    : "Unit updated successfully. ID: " + savedUnit.getId();

            Toast.makeText(
                    this,
                    message,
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
