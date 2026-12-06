package com.example.emergencylink.presentation.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.ComponentActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.Exceptions.ValidationException;
import com.example.emergencylink.R;
import com.example.emergencylink.presentation.components.SystemBarInsets;
import com.example.emergencylink.presentation.styles.InputStyles;
import com.example.emergencylink.presentation.viewModels.LoginViewModel;

/**
 * activity that represents the login page of the application
 */
public class LoginActivity extends ComponentActivity {

    private LoginViewModel viewModel;       //view model for the activity

    //Need this to reset sessionToken when you go back to the login screen
    protected void onResume(){
        super.onResume();
        ((EmergencyLink) getApplication()).setSessionToken(null);
    }

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ((EmergencyLink) getApplication()).setSessionToken(null);
        setContentView(R.layout.activity_login_view);
        SystemBarInsets.applyTo(findViewById(R.id.loginRoot));

        //page elements (views)
        Button loginButton = findViewById(R.id.login_confirm_button);
        Button createButton = findViewById(R.id.login_create_button);
        EditText username = findViewById(R.id.login_username_field);
        EditText password = findViewById(R.id.login_password_field);
        TextView errorMsg = findViewById(R.id.login_error_msg);

        // initialize or retrieve the existing view model
        viewModel = new ViewModelProvider(this, ViewModelProvider.Factory.from(LoginViewModel.initializer))
                .get(LoginViewModel.class);

        // observe for changes in the validity of the username
        viewModel.getIsValidUserName().observe(this, valid -> {
            InputStyles.SetInputError(valid,"username",viewModel.getErrorMsg().getValue(),username);
            InputStyles.StyleInputContainer(username, valid);
        });

        // observe for changes in the validity of the password
        viewModel.getIsValidPassword().observe(this, valid -> {
            InputStyles.SetInputError(valid,"password",viewModel.getErrorMsg().getValue(),password);
            InputStyles.StyleInputContainer(password, valid);
        });

        // observe for changes in the error message
        viewModel.getErrorMsg().observe(this, (errors) -> errorMsg.setText(printErrorMsg(errors)));

        //intent to navigate to incidents page
        Intent mainActivity = new Intent(this, MainActivity.class);
        Intent firstResponderActivity = new Intent(this, FirstResponderActivity.class);

        //intent to navigate to user creation page
        Intent userCreationActivity = new Intent(this, UserActivity.class);

        //sets up click listener for the login button
        //pass username, password and a callback function to the onclick handler
        loginButton.setOnClickListener(view -> viewModel.onLoginClick(username.getText().toString()
                , password.getText().toString()
                , mainActivity
                , firstResponderActivity
                , this));

        //set up click listener for sign up button
        createButton.setOnClickListener(view -> startActivity(userCreationActivity));
    }

    /**
     * get the first error message to display or none
     * @param errorMsg list of all error messages from validation with delimiter
     * @return the first error message if any or null
     */
    private String printErrorMsg(String errorMsg){

        if(!errorMsg.isEmpty())return errorMsg.split(ValidationException.DELIMITER)[0].trim();
        else return null;
    }
}

