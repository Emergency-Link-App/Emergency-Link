package com.example.emergencylink.presentation.view;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.ComponentActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.presentation.components.SystemBarInsets;
import com.example.emergencylink.presentation.viewModels.UserListViewModel;

import java.util.function.Consumer;
import java.util.function.Function;

// Screen that shows all users.
public class UserListActivity extends ComponentActivity {
    private UserListViewModel viewModel;
    private UserAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_list);
        setTitle("Users");
        SystemBarInsets.applyTo(findViewById(R.id.userListRoot));


        viewModel = new ViewModelProvider(
                this,
                ViewModelProvider.Factory.from(
                        UserListViewModel.initializer
                )
        ).get(UserListViewModel.class);

        RecyclerView recyclerView =
                findViewById(R.id.recyclerViewResponders);
        TextView emptyText = findViewById(R.id.textNoUsers);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new UserAdapter();
        recyclerView.setAdapter(adapter);

        // Updates the list and the empty message whenever the data changes.
        viewModel.getUsers().observe(this, responders -> {
            adapter.setUsers(responders);
            emptyText.setVisibility(
                    responders.isEmpty() ? View.VISIBLE : View.GONE);
        });

        viewModel.loadUsers();
        setupFilters();
    }

    // Connecting the three filter dropdowns to the ViewModel.
    private void setupFilters() {
        setupFilter(
                findViewById(R.id.spinnerUserTypeFilter),
                UserType.values(),
                type -> type == UserType.FirstResponder ? "First Responder" : type.name(),
                viewModel.getUserTypeFilter(),
                viewModel::setUserTypeFilter);

        setupFilter(
                findViewById(R.id.spinnerStatusFilter),
                CallStatus.values(),
                CallStatus::getDisplayValue,
                viewModel.getStatusFilter(),
                viewModel::setStatusFilter);

        setupFilter(
                findViewById(R.id.spinnerIncidentTypeFilter),
                IncidentType.values(),
                IncidentType::getDisplayValue,
                viewModel.getIncidentTypeFilter(),
                viewModel::setIncidentTypeFilter);
    }

    // Fills one dropdown with "All" plus the enum values, selects the current filter,
    // and reports changes. Position 0 ("All") is reported as null (no filter).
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

    // Refresh so statuses are current when returning to this screen.
    @Override
    protected void onResume() {
        super.onResume();

        if (viewModel != null) {
            viewModel.loadUsers();
        }
    }
}