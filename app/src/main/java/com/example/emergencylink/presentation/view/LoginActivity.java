package com.example.emergencylink.presentation.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.ComponentActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.emergencylink.Exceptions.ValidationException;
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

        // observe for changes in the validity of the username
        viewModel.getIsValidUserName().observe(this, valid -> {
            setErrorMsg(valid,"username",viewModel.getErrorMsg().getValue(),username);
            styleInput(username, valid);
        });

        // observe for changes in the validity of the password
        viewModel.getIsValidPassword().observe(this, valid -> {
            setErrorMsg(valid,"password",viewModel.getErrorMsg().getValue(),password);
            styleInput(password, valid);
        });

        // observe for changes in the error message
        viewModel.getErrorMsg().observe(this, (errors) ->{
            errorMsg.setText(printErrorMsg(errors));
        });

        //intent to navigate to incidents page
        Intent mainActivity = new Intent(this, MainActivity.class);

        //intent to navigate to user creation page
        Intent userCreationActivity = new Intent(this, UserCreationActivity.class);

        //sets up click listener for the login button
        //pass username, password and a callback function to the onclick handler
        loginButton.setOnClickListener(view -> viewModel.onLoginClick(username.getText().toString()
                , password.getText().toString()
                , () -> onSuccessCallBack(mainActivity)));

        //set up click listener for sign up button
        createButton.setOnClickListener(view -> startActivity(userCreationActivity));
    }

    /**
     * Get the error message for a particular field and set it if it exists
     * @param key of error that is being searched for
     * @param errorMsg received from validator
     */
    private void setErrorMsg(boolean isValid, String key, String errorMsg, EditText element){

        if(!isValid && errorMsg != null){
            String[] errors = errorMsg.split(ValidationException.DELIMITER);

            //find the error for this key and set the error state of the field
            for(String error : errors){
                if(error.trim().toLowerCase().contains(key)) {
                    element.setError(error.trim());
                }
            }
        // reset the error state of the field
        }else element.setError(null);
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

    /**
     * Apply background to an input depending on its error state
     * @param input to apply styles to
     * @param valid error state of the input
     */
    private void styleInput(EditText input, boolean valid){
        if(valid) input.setBackgroundResource(R.drawable.input_background);
        else input.setBackgroundResource(R.drawable.input_error);
    }

    /**
     * callback for a successful login.
     * displays a toast then navigates to the next page
     * @param activity to navigate to
     */
    private void onSuccessCallBack(Intent activity){
        Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show();
        startActivity(activity);
    }
}



