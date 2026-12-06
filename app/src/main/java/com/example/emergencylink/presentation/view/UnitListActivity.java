package com.example.emergencylink.presentation.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.ComponentActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.presentation.components.SystemBarInsets;
import com.example.emergencylink.presentation.viewModels.UnitListViewModel;

import java.util.function.Consumer;
import java.util.function.Function;

public class UnitListActivity extends ComponentActivity {
    private UnitListViewModel viewModel;
    private UnitAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_unit_list);
        setTitle("Units");
        SystemBarInsets.applyTo(findViewById(R.id.unitListRoot));


        // Find the Create Unit button.
        Button createUnitButton = findViewById(R.id.btnCreateUnit);

        // Open the unit creation screen.
        createUnitButton.setOnClickListener(
                view -> showUnitCreation()
        );

        viewModel = new ViewModelProvider(
                this,
                ViewModelProvider.Factory.from(
                        UnitListViewModel.initializer
                )
        ).get(UnitListViewModel.class);

        RecyclerView recyclerView =
                findViewById(R.id.recyclerViewUnits);
        TextView emptyText = findViewById(R.id.textNoUnits);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new UnitAdapter(unit -> showUnitEdit(unit.getId()));
        recyclerView.setAdapter(adapter);

        // Updates the list and the empty message whenever the data changes.
        viewModel.getUnits().observe(this, responders -> {
            adapter.setUnits(responders);
            emptyText.setVisibility(
                    responders.isEmpty() ? View.VISIBLE : View.GONE);
        });

        viewModel.loadUnits();
        setupFilters();
    }

    private void setupFilters() {
        setupFilter(
                findViewById(R.id.spinnerUnitTypeFilter),
                IncidentType.values(),
                IncidentType::getDisplayValue,
                viewModel.getIncidentTypeFilter(),
                viewModel::setIncidentTypeFilter);
    }

    private <T> void setupFilter(
            Spinner spinner,
            T[] values,
            Function<T, String> label,
            T current,
            Consumer<T> onChange) {

        String[] options = new String[values.length + 1];
        options[0] = "All";
        int selected = 0;

        for (int i = 0; i < values.length; i++) {
            options[i + 1] = label.apply(values[i]);
            if (values[i] == current) {
                selected = i + 1;
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setSelection(selected);

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                onChange.accept(position == 0 ? null : values[position - 1]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }
    @Override
    protected void onResume() {
        super.onResume();

        if (viewModel != null) {
            viewModel.loadUnits();
        }
    }

    // Opens the unit creation screen.
    private void showUnitCreation() {
        startActivity(new Intent(this, UnitCreationActivity.class));
    }

    private void showUnitEdit(int unitId) {
        Intent intent = new Intent(
                this,
                UnitCreationActivity.class
        );

        // Pass the selected unit's ID to the form.
        intent.putExtra("UNIT_ID", unitId);

        startActivity(intent);
    }

}


