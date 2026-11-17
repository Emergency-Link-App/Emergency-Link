package com.example.emergencylink.presentation.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.presentation.viewModels.FirstResponderPrevViewModel;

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


    }

    /**
     * Repopulate the page data
     * @param incident most recent incident if any
     * @param viewModel first responder view model
     * @param pageViews text field to be populated
     */
    private void refreshPage(Incident incident, FirstResponderPrevViewModel viewModel, PageViews pageViews){

    }

    /**
     * inner class to help parse data better
     */
    private static class PageViews {

    }
}