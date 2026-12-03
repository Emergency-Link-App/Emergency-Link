package com.example.emergencylink.presentation.view;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentTransaction;


import com.example.emergencylink.R;
import com.example.emergencylink.presentation.components.SystemBarInsets;
import com.example.emergencylink.presentation.fragments.FirstResponderListFragment;

/**
 * class represents the base activity fragment for all things related to first responder user UI
 * first responders can view their assigned incidents with this activity
 */
public class FirstResponderActivity extends FragmentActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_first_responder);
        SystemBarInsets.applyTo(findViewById(R.id.firstResponderRoot));
        Fragment listFragment = new FirstResponderListFragment();      //list fragment

        // Get fragment manager and begin fragment transaction
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();

        // set the initial fragment to the list view
        fragmentTransaction.replace(R.id.fr_fragment_container, listFragment);

        //sets the fragment into view
        fragmentTransaction.commit();
    }
}