package com.example.emergencylink.presentation.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.emergencylink.R;
import com.example.emergencylink.presentation.styles.ToggleVisibility;
import com.example.emergencylink.presentation.viewModels.UserViewModel;

public class UserEditFragment extends Fragment {

    //inflate the fragment. at this stage of the life cycle you are jost attaching the host to te fragment mainly
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_user_edit, container, false);
    }

    // this is called after the views are created and visible.
    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        //set up view model
        UserViewModel viewModel = new ViewModelProvider(this, ViewModelProvider.Factory.from(UserViewModel.initializer))
                .get(UserViewModel.class);

        //reference page views
        EditText username = view.findViewById(R.id.usc_username_field);
        EditText password = view.findViewById(R.id.usc_password_field);
        EditText fName = view.findViewById(R.id.usc_fname_field);
        EditText lName = view.findViewById(R.id.usc_lname_field);
        Spinner userType = view.findViewById(R.id.usc_user_type_field);
        Spinner callStatus = view.findViewById(R.id.usc_responder_status);
        Spinner incidentType = view.findViewById(R.id.usc_inc_type_field);
        TextView errorMsg = view.findViewById(R.id.usc_errorMsg);
        Button confirmButton = view.findViewById(R.id.usc_confirm_button);
        Button cancelButton = view.findViewById(R.id.usc_back_button);

        // observe for changes to title
        viewModel.getUsername().observe(getViewLifecycleOwner(), username::setText);
        viewModel.getPassword().observe(getViewLifecycleOwner(), password::setText);
        viewModel.getFName().observe(getViewLifecycleOwner(), fName::setText);
        viewModel.getLName().observe(getViewLifecycleOwner(), lName::setText);
//        viewModel.getUserType().observe(getViewLifecycleOwner(), (i) -> userType.setText(i.name()));
//        viewModel.getCallStatus().observe(getViewLifecycleOwner(), (i) -> callStatus.setText(i.name()));
//        viewModel.getIncidentType().observe(getViewLifecycleOwner(), (i) -> incidentType.setText(i.name()));

        //set error message
        viewModel.getErrorMsg().observe(getViewLifecycleOwner(), error -> {
            boolean isError = errorMsg != null;
            if(isError) errorMsg.setText(error);       //set the display text
            ToggleVisibility.Toggle(errorMsg, isError);   //set the visibility of the error dialogue
        });

        //listener for submitting changes
        confirmButton.setOnClickListener(i -> onSubmit());

        //listener to cancel
        cancelButton.setOnClickListener(i ->{});
    }

    private void onSubmit(){

    }
}