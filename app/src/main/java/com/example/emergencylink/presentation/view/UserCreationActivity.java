package com.example.emergencylink.presentation.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.ComponentActivity;

import com.example.emergencylink.R;


public class UserCreationActivity extends ComponentActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_creation);

        //refs to input fields and buttons
        EditText username = findViewById(R.id.usc_username_field);
        EditText password = findViewById(R.id.usc_password_field);
        EditText fname = findViewById(R.id.usc_fname_field);
        EditText lname = findViewById(R.id.usc_lname_field);
        EditText userType = findViewById(R.id.usc_user_type_field);
        Button confirmBttn = findViewById(R.id.usc_confirm_button);
        Button backBttn = findViewById(R.id.usc_back_button);

        //intent to navigate back to the login page
        Intent loginIntent = new Intent(this, LoginActivity.class);


        //set up click listener for the confirm button
        confirmBttn.setOnClickListener(view -> {});

        //set up click listener for back button
        confirmBttn.setOnClickListener(view -> startActivity(loginIntent));
    }

    //TODO remove this
    public void onSignUpClick(String username, String password, String fname, String lname, String usreType, Runnable callBack){}
}