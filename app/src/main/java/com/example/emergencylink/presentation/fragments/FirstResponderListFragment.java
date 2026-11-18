package com.example.emergencylink.presentation.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.presentation.view.IncidentAdapter;
import com.example.emergencylink.presentation.viewModels.FirstResponderListViewModel;

import java.util.List;

public class FirstResponderListFragment extends Fragment {

    private static final int MAX_DISPLAY = 20;

    //inflate the fragment. at this stage of the life cycle you are jost attaching the host to te fragment mainly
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

        //TODO do something with error message
        //fetch the 20 latest incidents
        List<Incident> incidents = viewModel.fetchLatestIncidents(MAX_DISPLAY);

        //set up recycle view
        RecyclerView recyclerView = view.findViewById(R.id.fr_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        IncidentAdapter adapter = IncidentAdapter.CreateAdapter(incidents, this::onIncidentClick);
        recyclerView.setAdapter(adapter);

        //set on click listener for refresh button to refetch UI data
        refreshButton.setOnClickListener(v -> refreshPage(viewModel, adapter));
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
     * Repopulate the page data
     * @param viewModel first responder view model
     */
    private void refreshPage(FirstResponderListViewModel viewModel, IncidentAdapter adapter){
        //fetch latest incidents
        List<Incident> incidents = viewModel.fetchLatestIncidents(MAX_DISPLAY);

        if(!incidents.isEmpty()) adapter.refreshAdapter(incidents);
    }
}