package com.example.emergencylink.presentation.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.presentation.styles.ToggleVisibility;
import com.example.emergencylink.presentation.view.IncidentAdapter;
import com.example.emergencylink.presentation.view.MapActivity;
import com.example.emergencylink.presentation.view.UserActivity;
import com.example.emergencylink.presentation.viewModels.FirstResponderListViewModel;

import java.util.List;

/**
 * Class represents a fragment for the first responder page
 * this is the first page first responders see on login
 * contains information about all their pending and completed incidents
 */
public class FirstResponderListFragment extends Fragment {

    private static final int MAX_DISPLAY = 20;

    //inflate the fragment. at this stage of the life cycle you are just attaching the host to te fragment mainly
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_first_responder_list, container, false);
    }

    // this is called after the views are created and visible.
    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        //initialize view model
        FirstResponderListViewModel viewModel = new ViewModelProvider(this, ViewModelProvider.Factory.from(FirstResponderListViewModel.initializer))
                                                                     .get(FirstResponderListViewModel.class);

        Button refreshButton = view.findViewById(R.id.frl_refresh);
        Button profileButton = view.findViewById(R.id.frl_profile);
        TextView pagePrompt = view.findViewById(R.id.frl_no_incident);

        //set up intent for routing to user profile
        Intent userProfile = new Intent(view.getContext(), UserActivity.class);
        userProfile.putExtra(UserActivity.EXTRA_EDIT_MODE, true);

        //observe changes in error message
        //display page prompt if there is none
        viewModel.getIncidents().observe(getViewLifecycleOwner() ,incidents -> {

            //display page prompt if there are no incidents
            ToggleVisibility.Toggle(pagePrompt, incidents == null || incidents.isEmpty());
        });

        //observe changes in error message
        //change page prompt text if there is an error
        viewModel.getErrorMsg().observe(getViewLifecycleOwner() , err -> {

            //display error if there is one otherwise, default prompt
            if(err == null) pagePrompt.setText(R.string.no_incidents);
            else pagePrompt.setText(err);
        });

        //fetch the 20 latest incidents
        List<Incident> incidents = viewModel.fetchLatestIncidents(MAX_DISPLAY);

        //set up recycle view
        RecyclerView recyclerView = view.findViewById(R.id.fr_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        IncidentAdapter adapter = IncidentAdapter.CreateAdapter(incidents, this::onIncidentClick, this::onMapClick);
        recyclerView.setAdapter(adapter);

        //set on click listener for refresh button to refetch UI data
        refreshButton.setOnClickListener(v -> refreshPage(viewModel, adapter, view));

        //set on click for profile button
        profileButton.setOnClickListener(v -> startActivity(userProfile));
    }


    /**
     * on click listener for incident items.
     * routes to the incident preview page
     * @param incident that was clicked
     */
    private void onIncidentClick(Incident incident){
        //bundle data to pass on
        Bundle bundle = new Bundle();
        bundle.putInt(SessionToken.KEY, incident.getId());

        //store incident ID
        FirstResponderPrevFragment prevFrag = new FirstResponderPrevFragment();
        prevFrag.setArguments(bundle);

        //navigate to the preview fragment
        FragmentTransaction fragmentTransaction = getParentFragmentManager().beginTransaction()
                .replace(R.id.fr_fragment_container, prevFrag)
                .addToBackStack(null);

        fragmentTransaction.commit();
    }

    /**
     * on click listener for an incident's map button.
     * opens the map showing that incident
     * @param incident whose map button was clicked
     */
    private void onMapClick(Incident incident){
        startActivity(MapActivity.newIntent(requireContext(), incident.getId()));
    }

    /**
     * Repopulate the page data
     * @param viewModel first responder view model
     * @param adapter containing incident list
     * @param view reference to this fragment
     */
    private void refreshPage(FirstResponderListViewModel viewModel, IncidentAdapter adapter, View view){
        //fetch latest incidents
        List<Incident> incidents = viewModel.fetchLatestIncidents(MAX_DISPLAY);

        //refresh page UI
        if(incidents != null && !incidents.isEmpty()) adapter.refreshAdapter(incidents);

        //alert the user
        Toast.makeText(view.getContext(), "Refreshing...",Toast.LENGTH_SHORT).show();
    }
}