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

    //inflate the fragment. at this stage of the life cycle you are jost attaching the host to te fragment mainly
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


        //holds page views
        PageViews views = new PageViews(username, fName, lName, userType, callStatus, incidentType, errorMsg);

        //populate page
        refreshPage(viewModel, views);

        //refresh page data when you click refresh button
        toEditButton.setOnClickListener(v -> toEditView());
    }

    /**
     * Repopulate the page data
     * @param viewModel first responder view model
     * @param pageViews text field to be populated
     */
    private void refreshPage(UserViewModel viewModel, PageViews pageViews){

        User user = viewModel.fetchUser();

        if(user != null) {

            //feed incident data to view observers
            viewModel.inflateData(user);

            // observe for changes to title
            viewModel.getUsername().observe(getViewLifecycleOwner(), pageViews.username::setText);
            viewModel.getFName().observe(getViewLifecycleOwner(), pageViews.fName::setText);
            viewModel.getLName().observe(getViewLifecycleOwner(), pageViews.lName::setText);
            viewModel.getUserType().observe(getViewLifecycleOwner(), (i) -> pageViews.userType.setText(i.name()));
            viewModel.getCallStatus().observe(getViewLifecycleOwner(), (i) -> pageViews.callStatus.setText(i.name()));
            viewModel.getIncidentType().observe(getViewLifecycleOwner(), (i) -> pageViews.incidentType.setText(i.name()));
        }

        //set error message
        viewModel.getErrorMsg().observe(getViewLifecycleOwner(), errorMsg -> {
            boolean isError = errorMsg != null;
            if(isError) pageViews.errorMsg.setText(errorMsg);       //set the display text
            ToggleVisibility.Toggle(pageViews.errorMsg, isError);   //set the visibility of the error dialogue
        });
    }

    /**
     * navigates to the user edit fragment
     */
    private void toEditView(){

        //set up transaction manager
        FragmentTransaction fragmentTransaction = getParentFragmentManager().beginTransaction()
                .replace(R.id.user_fragment_container, new UserEditFragment())
                .addToBackStack(null);

        //commit transaction
        fragmentTransaction.commit();
    }

    /**
     * inner class to help parse data better
     */
    private static class PageViews {
        private final TextView username;
        private final TextView fName;
        private final TextView lName;
        private final TextView userType;
        private final TextView callStatus;
        private final TextView incidentType;
        private final TextView errorMsg;

        private PageViews(TextView username, TextView fName, TextView lName, TextView userType, TextView callStatus, TextView incidentType, TextView errorMsg) {
            this.username = username;
            this.fName = fName;
            this.lName = lName;
            this.userType = userType;
            this.callStatus = callStatus;
            this.incidentType = incidentType;
            this.errorMsg = errorMsg;
        }
    }
}