package com.example.emergencylink.presentation.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.ComponentActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.presentation.MainActivity;
import com.example.emergencylink.presentation.viewModels.UserCreationViewModel;


public class UserCreationActivity extends ComponentActivity {

    private UserCreationViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_creation);

        //refs to input fields and buttons
        EditText username = findViewById(R.id.usc_username_field);
        EditText password = findViewById(R.id.usc_password_field);
        EditText fname = findViewById(R.id.usc_fname_field);
        EditText lname = findViewById(R.id.usc_lname_field);
        Spinner userType = findViewById(R.id.usc_user_type_field);
        Button confirmBttn = findViewById(R.id.usc_confirm_button);
        Button backBttn = findViewById(R.id.usc_back_button);
        TextView errorMsg = findViewById(R.id.usc_errorMsg);

        // 1. Initialize or retrieve the existing ViewModel
        viewModel = new ViewModelProvider(this, ViewModelProvider.Factory.from(UserCreationViewModel.initializer))
                .get(UserCreationViewModel.class);

        //TODO: implement error styling
        // 2. Observe the LiveData for automatic UI updates
        viewModel.getIsValidUsername().observe(this, newCount -> {
            //implement error styling
        });

        viewModel.getIsValidPassword().observe(this, newCount -> {
            //implement error styling
        });

        viewModel.getIsValidFName().observe(this, newCount -> {
            //implement error styling
        });

        viewModel.getIsValidLname().observe(this, newCount -> {
            //implement error styling
        });

        viewModel.getIsValidUserType().observe(this, newCount -> {
            //implement error styling
        });

        // Create an ArrayAdapter using the UserTpe enum
        ArrayAdapter<UserType> adapter = new ArrayAdapter<>(this
                , android.R.layout.simple_spinner_item
                , UserType.values());

        // Specify the layout to use when the list of choices appears.
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        // Apply the adapter to the spinner.
        userType.setAdapter(adapter);

        //set the error message
        viewModel.getErrorMsg().observe(this, errorMsg::setText);

        //intents to navigate back to the login page and to main activity
        Intent loginActivity = new Intent(this, LoginActivity.class);
        Intent mainActivity = new Intent(this, MainActivity.class);

        //set up click listener for the confirm button
        confirmBttn.setOnClickListener(view -> viewModel.onSignUpClick(username.getText().toString()
                ,password.getText().toString()
                ,fname.getText().toString()
                ,lname.getText().toString()
                ,(UserType) userType.getSelectedItem()
                ,mainActivity
                ,() -> pageNavCallBack(mainActivity)));

        //set up click listener for back button
        backBttn.setOnClickListener(view -> pageNavCallBack(loginActivity));
    }


    /**
     * call back function for successful user login
     * navigates to main activity without adding this one to the stack
     * @param activity page to navigate to
     */
    private void pageNavCallBack(Intent activity){
        startActivity(activity);
        finish();
    }
}