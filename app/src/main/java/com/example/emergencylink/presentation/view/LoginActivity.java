package com.example.emergencylink.presentation.view;

import android.os.Bundle;
import android.widget.Button;

import androidx.activity.ComponentActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.emergencylink.R;
import com.example.emergencylink.presentation.viewModels.LoginViewModel;


/**
 * activity that represents the login page of the application
 */
public class LoginActivity extends ComponentActivity {

    private LoginViewModel viewModel;       //view model for the activity

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_view);

        Button loginButton = (Button) findViewById(R.id.login_confirm_button);

        // initialize or retrieve the existing view model
        viewModel = new ViewModelProvider(this, ViewModelProvider.Factory.from(LoginViewModel.initializer))
                .get(LoginViewModel.class);

        // observe for changes in the corresponding state
        viewModel.getIsValidUserName().observe(this, newIsValid -> {
            //TODO
            //do something when validity of username changes
        });

        // observe for changes in the corresponding state
        viewModel.getIsValidPassword().observe(this, newIsValid -> {
            //TODO
            //do something when validity of password changes
        });

        // observe for changes in the corresponding state
        viewModel.getErrorMsg().observe(this, newErrorMsg -> {
            //TODO
            //do something when error message changes
        });

        //set up click listener for the login button
        loginButton.setOnClickListener(view -> viewModel.onLoginClick());
    }
}

