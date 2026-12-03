package com.example.emergencylink.presentation.view;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.ComponentActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emergencylink.R;
import com.example.emergencylink.presentation.components.SystemBarInsets;
import com.example.emergencylink.presentation.viewModels.HistoryListViewModel;

// Screen that shows the history of an incident.
public class HistoryListActivity extends ComponentActivity {
    public static final String EXTRA_INCIDENT_ID = "INCIDENT_ID";

    private HistoryListViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history_list);
        setTitle("History");
        SystemBarInsets.applyTo(findViewById(R.id.listItems));

        viewModel = new ViewModelProvider(
                this,
                ViewModelProvider.Factory.from(HistoryListViewModel.initializer)
        ).get(HistoryListViewModel.class);

        RecyclerView recyclerView = findViewById(R.id.recyclerHistoryViewItems);
        EditText incidentIdInput = findViewById(R.id.incidentIdInput);
        Button showButton = findViewById(R.id.btnShowHistory);
        TextView emptyText = findViewById(R.id.textNoHistory);

        HistoryAdapter adapter = new HistoryAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        viewModel.getHistory().observe(this, items -> {
            adapter.setItems(items);
            emptyText.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        });

        viewModel.getError().observe(this, msg -> {
            if (msg != null) {
                incidentIdInput.setError(msg);
            }
        });

        showButton.setOnClickListener(v -> {
            try {
                int id = Integer.parseInt(incidentIdInput.getText().toString().trim());
                viewModel.loadHistory(id);
            } catch (NumberFormatException e) {
                incidentIdInput.setError("Enter a valid incident ID");
            }
        });

        // If opened for a specific incident, load it straight away.
        int incidentId = getIntent().getIntExtra(EXTRA_INCIDENT_ID, -1);
        if (incidentId > 0) {
            incidentIdInput.setText(String.valueOf(incidentId));
            viewModel.loadHistory(incidentId);
        }
    }
}
