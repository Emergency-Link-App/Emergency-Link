package com.example.emergencylink.presentation.view;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentTransaction;


import com.example.emergencylink.R;
import com.example.emergencylink.presentation.components.SystemBarInsets;
import com.example.emergencylink.presentation.fragments.UserEditFragment;
import com.example.emergencylink.presentation.fragments.UserPreviewFragment;

/**
 * Base activity for all user centered pages
 * user creation, profile and edit
 */
public class UserActivity extends FragmentActivity {

    /** intent extra: true to open the profile of the logged-in user, false (default) to register a new user */
    public static final String EXTRA_EDIT_MODE = "EDIT_MODE";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);
        SystemBarInsets.applyTo(findViewById(R.id.userRoot));

        //edit mode is decided by the caller, not by whether a session exists
        boolean isEditMode = getIntent().getBooleanExtra(EXTRA_EDIT_MODE, false);

        //select initial fragment to display: profile preview if editing, empty form if registering
        Fragment initFragment = isEditMode ? new UserPreviewFragment() : UserEditFragment.newInstance(false);

        // Get fragment manager and begin fragment transaction
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();

        // set the initial fragment to the preview view
        fragmentTransaction.replace(R.id.user_fragment_container, initFragment);

        //sets the fragment into view
        fragmentTransaction.commit();
    }
}