package com.example.emergencylink.presentation.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.ComponentActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emergencylink.R;
import com.example.emergencylink.presentation.components.SystemBarInsets;
import com.example.emergencylink.presentation.viewModels.QueueViewModel;

/**
 * Screen that lists the incidents waiting for a unit, most urgent first, each with an
 * estimated wait. It updates by itself whenever the queue changes.
 */
public class QueueActivity extends ComponentActivity {

    private QueueViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_queue);
        SystemBarInsets.applyTo(findViewById(R.id.queueRoot));

        viewModel = new ViewModelProvider(
                this, ViewModelProvider.Factory.from(QueueViewModel.initializer)
        ).get(QueueViewModel.class);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewQueue);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        QueueAdapter adapter = new QueueAdapter(incident -> openIncident(incident.getId()));
        recyclerView.setAdapter(adapter);

        TextView emptyText = findViewById(R.id.textQueueEmpty);
        findViewById(R.id.btnQueueBack).setOnClickListener(v -> finish());

        // The list is already in order, so it is shown as given.
        viewModel.getQueue().observe(this, entries -> {
            adapter.setEntries(entries);
            emptyText.setVisibility(entries.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    /**
     * Opens the incident in the edit form so a unit can be assigned.
     * @param incidentId id of the tapped incident
     */
    private void openIncident(int incidentId) {
        Intent intent = new Intent(this, IncidentCreationActivity.class);
        intent.putExtra("INCIDENT_ID", incidentId);
        startActivity(intent);
    }
}