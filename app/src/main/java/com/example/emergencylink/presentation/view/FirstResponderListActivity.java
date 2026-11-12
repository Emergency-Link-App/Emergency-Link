package com.example.emergencylink.presentation.view;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.ComponentActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emergencylink.R;
import com.example.emergencylink.presentation.viewModels.FirstResponderListViewModel;

// Screen that shows all first responders.
public class FirstResponderListActivity extends ComponentActivity {
    private FirstResponderListViewModel viewModel;
    private FirstResponderAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_first_responder_list);
        setTitle("First Responders");

        viewModel = new ViewModelProvider(
                this,
                ViewModelProvider.Factory.from(
                        FirstResponderListViewModel.initializer
                )
        ).get(FirstResponderListViewModel.class);

        RecyclerView recyclerView =
                findViewById(R.id.recyclerViewResponders);
        TextView emptyText = findViewById(R.id.textNoResponders);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new FirstResponderAdapter();
        recyclerView.setAdapter(adapter);

        // Updates the list and the empty message whenever the data changes.
        viewModel.getResponders().observe(this, responders -> {
            adapter.setResponders(responders);
            emptyText.setVisibility(
                    responders.isEmpty() ? View.VISIBLE : View.GONE);
        });

        viewModel.loadResponders();
    }

    // Refresh so statuses are current when returning to this screen.
    @Override
    protected void onResume() {
        super.onResume();

        if (viewModel != null) {
            viewModel.loadResponders();
        }
    }
}