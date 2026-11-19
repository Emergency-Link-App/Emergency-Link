package com.example.emergencylink.presentation.view;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentTransaction;


import com.example.emergencylink.R;
import com.example.emergencylink.presentation.fragments.UserEditFragment;
import com.example.emergencylink.presentation.fragments.UserPreviewFragment;

public class UserActivity extends FragmentActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);

        //set up page fragments
        Fragment previewFragment = new UserPreviewFragment();
        Fragment editFragment = new UserEditFragment();

        // Get fragment manager and begin fragment transaction
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();

        // set the initial fragment to the list view
        fragmentTransaction.replace(R.id.user_fragment_container, previewFragment);

        //sets the fragment into view
        fragmentTransaction.commit();
    }
}