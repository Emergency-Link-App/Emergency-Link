package com.example.emergencylink.presentation.view;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;

import androidx.activity.ComponentActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.FirstResponder;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.presentation.ResponderOption;
import com.example.emergencylink.presentation.viewModels.IncidentCreationViewModel;

import java.util.ArrayList;
import java.util.List;

public class IncidentCreationActivity extends ComponentActivity {
    private IncidentCreationViewModel viewModel;
    private IncidentCreationViewInitializer views;
    @Override
    //Creates the add incident page
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = getViewModel();
        setContentView(R.layout.activity_incident_creation);
        views = new IncidentCreationViewInitializer(this);

        views.getIncidentTypeSpinner().setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long id) {
                if (position > 0) {
                    updateFirstRespondersSpinner(IncidentType.values()[position - 1]);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

    }

    private void updateFirstRespondersSpinner(IncidentType type){
        List<User> users = viewModel.getFirstResponders(type);
        List<ResponderOption> options = new ArrayList<>();
        for (User user: users) {
            options.add(new ResponderOption((FirstResponder)user));
        }
        views.setResponderOptions(options);
    }

    private IncidentCreationViewModel getViewModel(){
        return new ViewModelProvider(
                this,
                ViewModelProvider.Factory.from(IncidentCreationViewModel.initializer)
        ).get(IncidentCreationViewModel.class);

    }
}
