package com.example.emergencylink.presentation.view;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.ComponentActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emergencylink.R;
import com.example.emergencylink.presentation.viewModels.UserListViewModel;

// Screen that shows all users.
public class UserListActivity extends ComponentActivity {
    private UserListViewModel viewModel;
    private UserAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_list);
        setTitle("First Responders");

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