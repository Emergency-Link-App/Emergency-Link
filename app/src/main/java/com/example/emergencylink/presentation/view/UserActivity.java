package com.example.emergencylink.presentation.view;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;


import com.example.emergencylink.R;
import com.example.emergencylink.presentation.components.SystemBarInsets;
import com.example.emergencylink.presentation.fragments.UserEditFragment;
import com.example.emergencylink.presentation.fragments.UserPreviewFragment;
import com.example.emergencylink.presentation.viewModels.UserViewModel;

/**
 * Base activity for all user centered pages
 * user creation, profile and edit
 */
public class UserActivity extends FragmentActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);
        SystemBarInsets.applyTo(findViewById(R.id.userRoot));

        //set up view model
        UserViewModel viewModel = new ViewModelProvider(this, ViewModelProvider.Factory.from(UserViewModel.initializer))
                .get(UserViewModel.class);

        //set up page fragments
        Fragment previewFragment = new UserPreviewFragment();
        Fragment editFragment = new UserEditFragment();

        //select initial fragment to display
        Fragment initFragment = (viewModel.hasToken()) ? previewFragment : editFragment;

        // Get fragment manager and begin fragment transaction
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();

        // set the initial fragment to the preview view
        fragmentTransaction.replace(R.id.user_fragment_container, initFragment);

        //sets the fragment into view
        fragmentTransaction.commit();
    }
}