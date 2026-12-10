package com.example.emergencylink.presentation.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import com.example.emergencylink.Exceptions.ValidationException;
import com.example.emergencylink.R;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.presentation.styles.InputStyles;
import com.example.emergencylink.presentation.styles.SpinnerStyles;
import com.example.emergencylink.presentation.styles.ToggleVisibility;
import com.example.emergencylink.presentation.util.Router;
import com.example.emergencylink.presentation.util.SpinnerUtil;
import com.example.emergencylink.presentation.view.LoginActivity;
import com.example.emergencylink.presentation.viewModels.UserViewModel;

public class UserEditFragment extends Fragment {

    private static final String ARG_EDIT_MODE = "EDIT_MODE";

    /**
     * Create the user form
     * @param isEditMode true to edit the logged-in user, false to register a new user
     * @return the fragment
     */
    public static UserEditFragment newInstance(boolean isEditMode){
        UserEditFragment fragment = new UserEditFragment();
        Bundle args = new Bundle();
        args.putBoolean(ARG_EDIT_MODE, isEditMode);
        fragment.setArguments(args);
        return fragment;
    }

    //inflate the fragment. at this stage of the life cycle you are just attaching the host to te fragment mainly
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

        final boolean IS_EDIT_MODE = getArguments() != null && getArguments().getBoolean(ARG_EDIT_MODE, false);    //true if page is in edit mode

        //reference page views
        EditText username = view.findViewById(R.id.use_username_field);
        EditText password = view.findViewById(R.id.use_password_field);
        EditText fName = view.findViewById(R.id.use_fname_field);
        EditText lName = view.findViewById(R.id.use_lname_field);
        Spinner userType = view.findViewById(R.id.use_user_type_field);
        Spinner callStatus = view.findViewById(R.id.use_responder_status);
        TextView callStatusTitle = view.findViewById(R.id.use_call_title);
        Spinner incidentType = view.findViewById(R.id.use_inc_type_field);
        TextView incidentTitle = view.findViewById(R.id.use_inc_type_title);
        TextView errorMsg = view.findViewById(R.id.use_errorMsg);
        Button confirmButton = view.findViewById(R.id.use_confirm_button);
        Button cancelButton = view.findViewById(R.id.use_back_button);

        // initialize spinners
        SpinnerUtil.InitializeSpinner(UserType.class, userType);
        SpinnerUtil.InitializeSpinner(CallStatus.class, callStatus);
        SpinnerUtil.InitializeSpinner(IncidentType.class, incidentType);

        //load page data
        if(IS_EDIT_MODE) loadData(viewModel, username, password, fName, lName, userType, callStatus, incidentType);

        // observe for changes to title
        viewModel.getUsername().observe(getViewLifecycleOwner(), valid -> {
            if (valid == null) return; //make sure the page is set up before doing this
            InputStyles.SetInputError(valid,"username",viewModel.getErrorMsg().getValue(), username);
            InputStyles.StyleInputContainer(username, valid);
        });

        viewModel.getPassword().observe(getViewLifecycleOwner(), valid -> {
            if (valid == null) return;
            InputStyles.SetInputError(valid,"password",viewModel.getErrorMsg().getValue(), password);
            InputStyles.StyleInputContainer(password, valid);
        });

        viewModel.getFName().observe(getViewLifecycleOwner(), valid -> {
            if (valid == null) return;
            InputStyles.SetInputError(valid,"first",viewModel.getErrorMsg().getValue(), fName);
            InputStyles.StyleInputContainer(fName, valid);
        });

        viewModel.getLName().observe(getViewLifecycleOwner(), valid -> {
            if (valid == null) return;
            InputStyles.SetInputError(valid,"last",viewModel.getErrorMsg().getValue(), lName);
            InputStyles.StyleInputContainer(lName, valid);
        });

        viewModel.getUserType().observe(getViewLifecycleOwner(), valid -> {
            if (valid == null) return;
            SpinnerStyles.StyleSpinnerContainer(userType, valid);
        });

        //only in edit mode
        if(IS_EDIT_MODE) {
            viewModel.getCallStatus().observe(getViewLifecycleOwner(), valid -> {
                if (valid == null) return;
                SpinnerStyles.StyleSpinnerContainer(callStatus, valid);
            });
        }else {
            ToggleVisibility.Toggle(callStatus, false);
            ToggleVisibility.Toggle(callStatusTitle, false);
        }

        viewModel.getIncidentType().observe(getViewLifecycleOwner(), valid -> {
            if (valid == null) return;
            SpinnerStyles.StyleSpinnerContainer(incidentType, valid);
        });

        //observe page data to display page prompt
        viewModel.getUser().observe(getViewLifecycleOwner(), user -> ToggleVisibility.Toggle(errorMsg, user == null));

        //set error message
        viewModel.getErrorMsg().observe(getViewLifecycleOwner(), error -> {
            if(error != null) errorMsg.setText(getError(error));
            else if(IS_EDIT_MODE) errorMsg.setText(R.string.no_user);
        });

        //listener for submitting changes
        confirmButton.setOnClickListener(i -> viewModel.onUpdate(
                  username.getText().toString()
                , password.getText().toString()
                , fName.getText().toString()
                , lName.getText().toString()
                , (UserType) userType.getSelectedItem()
                , (CallStatus) callStatus.getSelectedItem()
                , (IncidentType) incidentType.getSelectedItem()
                , IS_EDIT_MODE
                , () -> onConfirmClick(IS_EDIT_MODE, (UserType) userType.getSelectedItem())
        ));

        //listener to cancel
        cancelButton.setOnClickListener(i -> onCancelClick(IS_EDIT_MODE));

        //set up on change action to trigger incident type when first responder is set
        userType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                UserType selected = (UserType) parent.getItemAtPosition(position);

                boolean isFirstResponder = selected == UserType.FirstResponder;

                //toggle visibility of the incident type spinner if selected item is first responder
                ToggleVisibility.Toggle(incidentType, isFirstResponder);
                ToggleVisibility.Toggle(incidentTitle, isFirstResponder);

                //toggle call status
                if(IS_EDIT_MODE){
                    ToggleVisibility.Toggle(callStatus, isFirstResponder);
                    ToggleVisibility.Toggle(callStatusTitle, isFirstResponder);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    /**
     * load data into the input fields
     * @param viewModel ref to this view model
     * @param username page view ref
     * @param password page view ref
     * @param fName page view ref
     * @param lName page view ref
     * @param userType page view ref
     * @param callStatus page view ref
     * @param incidentType page view ref
     */
    private void loadData(UserViewModel viewModel
            , EditText username
            , EditText password
            , EditText fName
            , EditText lName
            , Spinner userType
            , Spinner callStatus
            , Spinner incidentType) {

        User user = viewModel.fetchUser();

        if(user != null){
            username.setText(user.getUserName());
            password.setText(user.getPassword());  //TODO
            fName.setText(user.getFirstName());
            lName.setText(user.getLastName());
            userType.setSelection(user.getUserType().ordinal());
            if (user.getCallStatus() != null) callStatus.setSelection(user.getCallStatus().ordinal());
            if (user.getIncidentType() != null) incidentType.setSelection(user.getIncidentType().ordinal());
        }
    }

    /**
     * Return a single error message from a list of error messages
     * @param errorMsg full error message
     * @return the first error message from the list
     */
    private String getError(String errorMsg){
        return errorMsg.split(ValidationException.DELIMITER)[0].trim();
    }

    /**
     * confirmation button click listener
     */
    private void onConfirmClick(boolean isEditMode, UserType userType){

        //route to profile if edit | route to main if create
        if(isEditMode){
            //set up transaction manager
            FragmentTransaction fragmentTransaction = getParentFragmentManager().beginTransaction()
                    .replace(R.id.user_fragment_container, new UserPreviewFragment());

            //commit transaction
            fragmentTransaction.commit();
        }else{
            //route to main activity
            Router.WelcomeRoute(this.getActivity(), userType);
        }
    }

    /**
     * cancel button click listener
     */
    private void onCancelClick(boolean isEditMode){

        //route to profile if edit | route to main if create
        if(isEditMode){
            //set up transaction manager
            FragmentTransaction fragmentTransaction = getParentFragmentManager().beginTransaction()
                    .replace(R.id.user_fragment_container, new UserPreviewFragment());

            //commit transaction
            fragmentTransaction.commit();
        }else{
            Intent loginActivity = new Intent(this.getActivity(), LoginActivity.class);

            //route to Log in activity
            Router.ActivityRoute(this.getActivity(), loginActivity, false);
        }
    }
}