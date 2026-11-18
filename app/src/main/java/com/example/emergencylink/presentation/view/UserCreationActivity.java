package com.example.emergencylink.presentation.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.ComponentActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.emergencylink.Exceptions.ValidationException;
import com.example.emergencylink.R;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.presentation.MainActivity;
import com.example.emergencylink.presentation.styles.InputStyles;
import com.example.emergencylink.presentation.styles.SpinnerStyles;
import com.example.emergencylink.presentation.styles.ToggleVisibility;
import com.example.emergencylink.presentation.viewModels.UserCreationViewModel;

import java.util.Objects;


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
        Spinner incidentType = findViewById(R.id.usc_inc_type_field);
        TextView incidentTitle = findViewById(R.id.usc_inc_type_title);
        Button confirmBttn = findViewById(R.id.usc_confirm_button);
        Button backBttn = findViewById(R.id.usc_back_button);
        TextView errorMsg = findViewById(R.id.usc_errorMsg);

        // 1. Initialize or retrieve the existing ViewModel
        viewModel = new ViewModelProvider(this, ViewModelProvider.Factory.from(UserCreationViewModel.initializer))
                .get(UserCreationViewModel.class);

        // 2. Observe the LiveData for automatic UI updates
        viewModel.getIsValidUsername().observe(this, valid -> {
            InputStyles.SetInputError(valid, "username", viewModel.getErrorMsg().getValue(),username);
            InputStyles.StyleInputContainer(username, valid);
        });

        viewModel.getIsValidPassword().observe(this, valid -> {
            InputStyles.SetInputError(valid, "password", viewModel.getErrorMsg().getValue(),password);
            InputStyles.StyleInputContainer(password, valid);
        });

        viewModel.getIsValidFName().observe(this, valid -> {
            InputStyles.SetInputError(valid, "first", viewModel.getErrorMsg().getValue(),fname);
            InputStyles.StyleInputContainer(fname, valid);
        });

        viewModel.getIsValidLname().observe(this, valid -> {
            InputStyles.SetInputError(valid, "last", viewModel.getErrorMsg().getValue(),lname);
            InputStyles.StyleInputContainer(lname, valid);
        });

        viewModel.getIsValidUserType().observe(this, valid -> {
            SpinnerStyles.StyleSpinnerContainer(userType, valid);
        });

        viewModel.getIsValidIncidentType().observe(this, valid -> {
            SpinnerStyles.StyleSpinnerContainer(incidentType, valid);
        });

        //set the error message
        viewModel.getErrorMsg().observe(this, (e) -> errorMsg.setText(e.split(ValidationException.DELIMITER)[0].trim()));

        // initialize spinners
        initializeSpinner(UserType.class, userType);
        initializeSpinner(IncidentType.class, incidentType);

        //intents to navigate back to the login page and to main activity
        Intent loginActivity = new Intent(this, LoginActivity.class);
        Intent mainActivity = new Intent(this, MainActivity.class);

        //set up click listener for the confirm button
        confirmBttn.setOnClickListener(view -> viewModel.onSignUpClick(username.getText().toString()
                ,password.getText().toString()
                ,fname.getText().toString()
                ,lname.getText().toString()
                ,(UserType) userType.getSelectedItem()
                ,(IncidentType) incidentType.getSelectedItem()
                ,() -> {
                    Toast.makeText(this,"User creation Successful", Toast.LENGTH_SHORT).show();
                    pageNavCallBack(mainActivity);
                }));

        //set up click listener for back button
        backBttn.setOnClickListener(view -> pageNavCallBack(loginActivity));


        //set up on change action to trigger incident type when first responder is set
        userType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                UserType selected = (UserType) parent.getItemAtPosition(position);

                //toggle visibility of the incident type spinner if selected item is first responder
                ToggleVisibility.Toggle(incidentType, selected == UserType.FirstResponder);
                ToggleVisibility.Toggle(incidentTitle, selected == UserType.FirstResponder);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    /**
     * sets up a spinner using an enum
     * @param enumClass enum class to display
     * @param spinner ref to spinner view
     * @param <T> enum class to display
     */
    private <T extends Enum<T>> void initializeSpinner(Class<T> enumClass, Spinner spinner){

        // Create an ArrayAdapter using the enum type
        ArrayAdapter<T> adapter = new ArrayAdapter<>(this
                , android.R.layout.simple_spinner_item
                , Objects.requireNonNull(enumClass.getEnumConstants()));

        // Specify the layout to use when the list of choices appears. (default android)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        // Apply the adapter to the spinner.
        spinner.setAdapter(adapter);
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