package com.example.emergencylink.presentation.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.presentation.viewModels.IncidentListItem;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// Adapter connects incident data to the RecyclerView.
public class IncidentAdapter extends RecyclerView.Adapter<IncidentAdapter.IncidentViewHolder> {
    // Stores the incidents to display.
    private List<IncidentListItem> incidents;

    private final OnIncidentClickListener listener;

    public IncidentAdapter(OnIncidentClickListener listener) {
        this.listener = listener;
        this.incidents = new ArrayList<>();
    }

    // Holds references to the inputs in one row.
    public static class IncidentViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        TextView location;
        TextView type;
        TextView status;
        TextView priority;
        TextView responder;

        public IncidentViewHolder(@NonNull View itemView) {
            super(itemView);

            // Connect each TextView to its XML view ID.
            title = itemView.findViewById(R.id.textIncidentTitle);
            location = itemView.findViewById(R.id.textIncidentLocation);
            type = itemView.findViewById(R.id.textIncidentType);
            status = itemView.findViewById(R.id.textIncidentStatus);
            priority = itemView.findViewById(R.id.textIncidentPriority);
            responder = itemView.findViewById(R.id.textIncidentResponder);
        }
    }

    // Creates a new row using the incident item XML layout.
    @NonNull
    @Override
    public IncidentViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_incident, parent, false);

        return new IncidentViewHolder(view);
    }

    // Displays an incident's information in the row.
    @Override
    public void onBindViewHolder(@NonNull IncidentViewHolder holder, int position) {
        // Get the incident at this list position.
        IncidentListItem item = incidents.get(position);
        Incident incident = item.getIncident();

        holder.itemView.setOnClickListener(
                view -> listener.onIncidentClick(incident)
        );

        // Set the text for each incident field.
        holder.responder.setText(item.getResponderNames());
        holder.title.setText(incident.getTitle());
        holder.location.setText(incident.getLocation());
        holder.type.setText(incident.getType().getDisplayValue());
        holder.status.setText(incident.getStatus().getDisplayValue());
        String priority = incident.getPriority().getDisplayValue();

        //Setting priority and setting colors
        holder.priority.setText("Priority: " + priority);
        holder.priority.setTextSize(20);
        holder.priority.setTypeface(null, android.graphics.Typeface.BOLD);

        switch (priority.toUpperCase(java.util.Locale.ROOT)) {
            case "CRITICAL":
                holder.priority.setTextColor(
                        android.graphics.Color.parseColor("#B71C1C"));
                break;
            case "HIGH":
                holder.priority.setTextColor(
                        android.graphics.Color.parseColor("#C62828"));
                break;

            case "MEDIUM":
                holder.priority.setTextColor(
                        android.graphics.Color.parseColor("#EF6C00"));
                break;

            case "LOW":
                holder.priority.setTextColor(
                        android.graphics.Color.parseColor("#2E7D32"));
                break;

            default:
                holder.priority.setTextColor(
                        android.graphics.Color.DKGRAY);
                break;
        }
    }

    // Returns the total number of incidents.
    @Override
    public int getItemCount() {
        return incidents.size();
    }

    // Replaces the displayed list with the latest data.
    public void setIncidents(List<IncidentListItem> newIncidents) {
        incidents.clear();                 // Remove old incidents.
        incidents.addAll(newIncidents);    // Add the updated incidents.
        notifyDataSetChanged();             // Refresh the RecyclerView.
    }

    /**
     * refresh the page UI with a new list of incidents
     * @param newIncidents new list of incidents
     */
    public void refreshAdapter(List<Incident> newIncidents) {

        if(incidents != null){
            //convert type
            List<IncidentListItem> newList = toIncidentList(newIncidents);

            //call replace function above
            setIncidents(newList);
        }
    }

    /**
     * Factory method to create adapter instances for incident recycle view
     * @param incidents list of incident to hold
     * @param listener function for on item click
     * @return adapter ready to set
     */
    public static IncidentAdapter CreateAdapter(List<Incident> incidents, OnIncidentClickListener listener){

        //set up adapter
        IncidentAdapter adapter = new IncidentAdapter(listener);

        //convert stream to list
        if(incidents != null) adapter.incidents = toIncidentList(incidents);

        //return the adapter to display
        return adapter;
    }

    /**
     * parses incidents to incident list item
     * @param incidents incident list to convert
     * @return parsed list
     */
    private static ArrayList<IncidentListItem> toIncidentList(List<Incident> incidents){
        //convert incidents to incident list item
        Stream<IncidentListItem> itemStream = incidents.stream().map(a -> new IncidentListItem(a, ""));

        //convert stream to list
        return itemStream.collect(Collectors.toCollection(ArrayList::new));
    }
}