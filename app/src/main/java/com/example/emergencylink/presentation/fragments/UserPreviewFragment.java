package com.example.emergencylink.presentation.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.presentation.styles.ToggleVisibility;
import com.example.emergencylink.presentation.viewModels.UserViewModel;

public class UserPreviewFragment extends Fragment {

    //inflate the fragment. at this stage of the life cycle you are just attaching the host to te fragment mainly
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_user_preview, container, false);
    }

    // this is called after the views are created and visible.
    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        //set up view model
        UserViewModel viewModel = new ViewModelProvider(this, ViewModelProvider.Factory.from(UserViewModel.initializer))
                .get(UserViewModel.class);

        TextView username = view.findViewById(R.id.usp_username);
        TextView fName = view.findViewById(R.id.usp_fname);
        TextView lName = view.findViewById(R.id.usp_lname);
        TextView userType = view.findViewById(R.id.usp_user_type);
        TextView callStatus = view.findViewById(R.id.usp_call_status);
        TextView incidentType = view.findViewById(R.id.usp_res_type);
        TextView errorMsg = view.findViewById(R.id.usp_error);
        Button toEditButton = view.findViewById(R.id.usp_edit_bttn);

        //populate page
        loadPageData(viewModel, username, fName, lName, userType, callStatus, incidentType);

        //observe page data to display page prompt
        viewModel.getUser().observe(getViewLifecycleOwner(), i -> {
            ToggleVisibility.Toggle(errorMsg, i == null);
        });

        // observer to set error message
        viewModel.getErrorMsg().observe(getViewLifecycleOwner(), error -> {
            if(error != null) errorMsg.setText(error);
            else errorMsg.setText(R.string.no_user);//set the display text
        });

        //refresh page data when you click refresh button
        toEditButton.setOnClickListener(v -> toEditView());
    }


    /**
     * Repopulate the page data
     * @param viewModel first responder view model
     * @param username ref to view
     * @param fName ref to view
     * @param lName ref to view
     * @param userType ref to view
     * @param callStatus ref to view
     * @param incidentType ref to view
     */
    private void loadPageData(UserViewModel viewModel
            , TextView username
            , TextView fName
            , TextView lName
            , TextView userType
            , TextView callStatus
            , TextView incidentType){

        //fetch the latest user data
        User user = viewModel.fetchUser();

        //feed incident data to view observers
        if (user != null){
            username.setText(user.getUserName());
            fName.setText(user.getFirstName());
            lName.setText(user.getLastName());
            userType.setText(user.getUserType().name());
            callStatus.setText(user.getCallStatus() != null ? user.getCallStatus().getDisplayValue() : "N/A");
            incidentType.setText(user.getIncidentType() != null ? user.getIncidentType().getDisplayValue() : "N/A");
        }
    }


    /**
     * navigates to the user edit fragment
     */
    private void toEditView(){

        //set up transaction manager
        FragmentTransaction fragmentTransaction = getParentFragmentManager().beginTransaction()
                .replace(R.id.user_fragment_container, UserEditFragment.newInstance(true))
                .addToBackStack(null);

        //commit transaction
        fragmentTransaction.commit();
    }
}