package com.example.emergencylink.presentation.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.presentation.view.IncidentAdapter;
import com.example.emergencylink.presentation.viewModels.FirstResponderPrevViewModel;

import java.util.List;

public class FirstResponderListFragment extends Fragment {

    //inflate the fragment. at this stage of the life cycle you are jost attaching the host to te fragment mainly
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_first_responder_list, container, false);
    }

    // this is called after the views are created and visible.
    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        FirstResponderPrevViewModel viewModel = new ViewModelProvider(this, ViewModelProvider.Factory.from(FirstResponderPrevViewModel.initializer))
                .get(FirstResponderPrevViewModel.class);

        //fetch the 20 latest incidents
        List<Incident> incidents = viewModel.fetchLatestIncident(20);


        RecyclerView recyclerView = view.findViewById(R.id.fr_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        IncidentAdapter adapter = IncidentAdapter.CreateAdapter(incidents, (e) -> {}); //TODO navigate to incident
        recyclerView.setAdapter(adapter);
    }

    /**
     * Repopulate the page data
     * @param incident most recent incident if any
     * @param viewModel first responder view model
     */
    private void refreshPage(Incident incident, FirstResponderPrevViewModel viewModel){
        //TODO implement
    }
}