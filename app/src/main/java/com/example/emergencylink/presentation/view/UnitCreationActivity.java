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
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.presentation.components.SystemBarInsets;
import com.example.emergencylink.presentation.viewModels.UnitCreationResult;
import com.example.emergencylink.presentation.viewModels.UnitCreationViewModel;

import java.util.ArrayList;
import java.util.List;

public class UnitCreationActivity extends ComponentActivity {

    private UnitCreationViewModel viewModel;
    private UnitCreationViewInitializer views;
    private final int defaultUnit = -1;
    // -1 means create mode; any valid unit ID means edit mode.
    private int unitId = defaultUnit;
    private Unit editingUnit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        unitId = getIntent().getIntExtra("UNIT_ID", -1);
        viewModel = getViewModel();

        setContentView(R.layout.activity_unit_creation);
        views = new UnitCreationViewInitializer(this);
        SystemBarInsets.applyTo(findViewById(R.id.unitCreationRoot));

        if (unitId == defaultUnit) {
            setTitle("Create Unit");
            views.getSubmitButton().setText("Create Unit");

            displayAssignedResponders(null);

        } else {
            setTitle("Edit Unit");
            views.getSubmitButton().setText("Save Changes");

            editingUnit = viewModel.getUnitById(unitId);

            if (editingUnit != null) {
                views.populateTextFields(editingUnit);
                views.populateDropdowns(editingUnit);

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
                            updateFirstRespondersList(
                                    IncidentType.values()[position - 1]
                            );
                        } else {
                            views.setResponderOptions(new ArrayList<>());
                            views.setSelectedResponders(new ArrayList<>());
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> adapterView) {
                    }
                });

        views.getSubmitButton().setOnClickListener(view -> submitUnit());

        // Route back to main activity.
        if(unitId == defaultUnit){
            views.getCancelButton().setOnClickListener(view -> {
                Intent mainActivity = new Intent(this, MainActivity.class);
                startActivity(mainActivity);
                finish();
            });
        }else{
            views.getCancelButton().setOnClickListener(view -> {
                Intent mainActivity = new Intent(this, UnitListActivity.class);
                startActivity(mainActivity);
                finish();
            });
        }
    }

    private void updateFirstRespondersList(IncidentType type) {

        // Retrieve eligible responders for the selected unit type.
        List<User> users = viewModel.getFirstResponders(type, editingUnit);

        views.setResponderOptions(users);

        // Restore all existing assignments when editing with the original type.
        if (editingUnit != null && type == editingUnit.getUnitType()) {

            List<User> assignedResponders =
                    viewModel.getAssignedResponderUsers(editingUnit);

            views.setSelectedResponders(assignedResponders);

        } else {

            // Different unit type: start with no responders selected.
            views.setSelectedResponders(new ArrayList<>());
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

        // 1. Read the text fields.
        String name = views.getNameInput()
                .getText().toString().trim();

        String location = views.getLocationInput()
                .getText().toString().trim();

        // 2. Read the unit type selection.
        int typePosition = views.getUnitTypeSpinner().getSelectedItemPosition();

        IncidentType type = typePosition == 0
                ? null
                : IncidentType.values()[typePosition - 1];

        // 3. Retrieve all checked first responders.
        List<User> selectedResponders = views.getSelectedResponders();

        // 4. Create or update the unit.
        UnitCreationResult result;

        if (unitId == defaultUnit) {

            result = viewModel.createUnit(
                    name,
                    type,
                    location,
                    selectedResponders, CallStatus.Available //Default to available.
            );

        } else {

            result = viewModel.updateUnit(
                    unitId,
                    name,
                    type,
                    location,
                    selectedResponders
            );
        }

        // 5. Display the result.
        if (result.isSuccessful()) {

            Unit savedUnit = result.getUnit();

            String message = (unitId == defaultUnit)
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
