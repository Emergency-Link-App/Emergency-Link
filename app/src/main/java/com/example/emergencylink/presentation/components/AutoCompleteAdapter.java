package com.example.emergencylink.presentation.components;

import android.content.Context;
import android.widget.ArrayAdapter;
import android.widget.Filter;
import android.widget.Filterable;

import androidx.annotation.NonNull;

import com.example.emergencylink.business.services.AddressService;
import com.example.emergencylink.business.util.Strings;
import com.example.emergencylink.objects.Coordinate;

import java.util.ArrayList;
import java.util.List;

/**
 * AutoCompleteAdapter allows us to define the data set used for the autocomplete for addresses.
 */
public class AutoCompleteAdapter extends ArrayAdapter<String> implements Filterable {
    private static final long FILTER_LIMIT = 4;
    private final AddressService addressService;
    private final List<Coordinate> results = new ArrayList<>();
    public AutoCompleteAdapter(@NonNull Context context, int resource, AddressService addressService) {
        super(context, resource);
        this.addressService = addressService;
    }
    @Override public int getCount() { return results.size(); }
    @Override public String getItem(int pos) { return results.get(pos).getAddress(); }

    //Gets a filter that will search for addresses that contain the user inputs address.
    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence charSequence) {

                FilterResults filterResults = new FilterResults();
                String input = null;
                if(charSequence ==null){
                    return filterResults;
                }
                input = charSequence.toString().trim();
                if(input.length()<AddressService.MINIMUM_LENGTH){
                    return filterResults;
                }

                //get suggestions from the address service.
                List<Coordinate> list = addressService.suggest(input,FILTER_LIMIT);
                filterResults.values = list;
                filterResults.count = list.size();





                return filterResults;
            }

            @Override
            protected void publishResults(CharSequence charSequence, FilterResults filterResults) {
                results.clear();
                if (filterResults.values != null) results.addAll((List<Coordinate>) filterResults.values);
                notifyDataSetChanged();
            }
        };
    }


}
