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

                if(charSequence ==null || charSequence.length()<AddressService.MINIMUM_LENGTH){
                    return filterResults;
                }

                //Building an address from the user input, cleaning it to avoid any sql injection shenanigans
                StringBuilder address = new StringBuilder();
                for(String word : charSequence.toString().trim().split("\\s+")){
                    String clean = word.replaceAll("[^A-Za-z0-9]", "");
                    if(!Strings.isBlank(clean)) address.append(clean);
                }

                //Return empty results again don't need to throw exception here
                if(address.length()==0) { return filterResults;}

                //get suggestions from the address service.
                List<Coordinate> list = addressService.suggest(address.toString().trim(),FILTER_LIMIT);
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
