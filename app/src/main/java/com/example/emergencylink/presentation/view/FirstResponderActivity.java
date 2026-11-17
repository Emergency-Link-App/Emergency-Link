package com.example.emergencylink.presentation.view;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentTransaction;


import com.example.emergencylink.R;
import com.example.emergencylink.presentation.fragments.FirstResponderListFragment;
import com.example.emergencylink.presentation.fragments.FirstResponderPrevFragment;

public class FirstResponderActivity extends FragmentActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_first_responder);

        Fragment previewFragment = new FirstResponderPrevFragment();      //preview fragment
        Fragment listFragment = new FirstResponderListFragment();      //list fragment

        // Get fragment manager and begin fragment transaction
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();

        // Replace fragment and commit
//        fragmentTransaction.replace(R.id.fr_preview, previewFragment);
        fragmentTransaction.replace(R.id.fr_fragment_container, listFragment);

        // if you want to enable backward navigation
        fragmentTransaction.addToBackStack(null);   //or a string for ref

        //sets the fragment into view
        fragmentTransaction.commit();
    }
}