package com.example.emergencylink.presentation.view;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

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

        //page elements (views)
        Button loginButton = findViewById(R.id.login_confirm_button);
        EditText username = findViewById(R.id.login_username_field);
        EditText password = findViewById(R.id.login_password_field);
        TextView errorMsg = findViewById(R.id.login_error_msg);

        // initialize or retrieve the existing view model
        viewModel = new ViewModelProvider(this, ViewModelProvider.Factory.from(LoginViewModel.initializer))
                .get(LoginViewModel.class);

        // observe for changes in the validity of the username
        viewModel.getIsValidUserName().observe(this, newIsValid -> {
            //TODO
            //do something when validity of username changes
            Log.d("test","invalid username");
        });

        // observe for changes in the validity of the password
        viewModel.getIsValidPassword().observe(this, newIsValid -> {
            //TODO
            //do something when validity of password changes
            Log.d("test","invalid password");
        });

        //TODO add some styling to this
        // observe for changes in the error message
        viewModel.getErrorMsg().observe(this, errorMsg::setText);

        //set up click listener for the login button
        //pass username and password in the onclick handler
        loginButton.setOnClickListener(view -> viewModel.onLoginClick(username.getText().toString(), password.getText().toString()));
    }
}

