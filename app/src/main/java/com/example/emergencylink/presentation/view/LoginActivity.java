package com.example.emergencylink.presentation.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.ComponentActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.emergencylink.R;
import com.example.emergencylink.presentation.MainActivity;
import com.example.emergencylink.presentation.viewModels.LoginViewModel;


/**
 * activity that represents the login page of the application
 */
public class LoginActivity extends ComponentActivity {

    private LoginViewModel viewModel;       //view model for the activity

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_view);

        //page elements (views)
        Button loginButton = findViewById(R.id.login_confirm_button);
        Button createButton = findViewById(R.id.login_create_button);
        EditText username = findViewById(R.id.login_username_field);
        EditText password = findViewById(R.id.login_password_field);
        TextView errorMsg = findViewById(R.id.login_error_msg);

        // initialize or retrieve the existing view model
        viewModel = new ViewModelProvider(this, ViewModelProvider.Factory.from(LoginViewModel.initializer))
                .get(LoginViewModel.class);

        //TODO do some styling
        // observe for changes in the validity of the username
        viewModel.getIsValidUserName().observe(this, newIsValid -> {

            // style the username field depending on state
            stylingHelper(username, newIsValid);
        });

        // observe for changes in the validity of the password
        viewModel.getIsValidPassword().observe(this, newIsValid -> {

            //do something when validity of password changes
            stylingHelper(password, newIsValid);
        });

        //TODO add some styling to this
        // observe for changes in the error message
        viewModel.getErrorMsg().observe(this, errorMsg::setText);

        //intent to navigate to incidents page
        Intent mainIntent = new Intent(this, MainActivity.class);

        //intent to navigate to user creation page
        Intent creationIntent = new Intent(this, UserCreationActivity.class);

        //sets up click listener for the login button
        //pass username, password and a callback function to the onclick handler
        loginButton.setOnClickListener(view -> viewModel.onLoginClick(username.getText().toString(), password.getText().toString(), () -> startActivity(mainIntent)));

        //set up click listener for sign up button
        createButton.setOnClickListener(view -> startActivity(creationIntent));
    }

    //idea for now
    private void stylingHelper(View view, Boolean isValid){
        if(isValid) errorFieldUnStyling(view);
        else errorFieldStyling(view);
    }

    private void errorFieldStyling(View view){

    }

    private void errorFieldUnStyling(View view){

    }
}

