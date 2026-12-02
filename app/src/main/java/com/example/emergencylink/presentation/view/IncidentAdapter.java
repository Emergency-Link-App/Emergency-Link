package com.example.emergencylink.presentation.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.presentation.styles.IncidentStyles;
import com.example.emergencylink.presentation.viewModels.IncidentListItem;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// Adapter connects incident data to the RecyclerView.
public class IncidentAdapter extends RecyclerView.Adapter<IncidentAdapter.IncidentViewHolder> {
    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());

    // Stores the incidents to display.
    private List<IncidentListItem> incidents;

    private final OnIncidentClickListener listener;

    // Optional: when set, each row shows a map button that calls this listener.
    private final OnIncidentClickListener mapListener;

    public IncidentAdapter(OnIncidentClickListener listener) {
        this(listener, null);
    }

    public IncidentAdapter(OnIncidentClickListener listener, OnIncidentClickListener mapListener) {
        this.listener = listener;
        this.mapListener = mapListener;
        this.incidents = new ArrayList<>();
    }

    // Holds references to the inputs in one row.
    public static class IncidentViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        TextView incidentId;
        TextView location;
        TextView type;
        TextView status;
        TextView priority;
        TextView responder;
        TextView created;
        TextView updated;
        Button mapButton;

        public IncidentViewHolder(@NonNull View itemView) {
            super(itemView);

            // Connect each TextView to its XML view ID.
            title = itemView.findViewById(R.id.textIncidentTitle);
            incidentId = itemView.findViewById(R.id.textIncidentId);
            location = itemView.findViewById(R.id.textIncidentLocation);
            type = itemView.findViewById(R.id.textIncidentType);
            status = itemView.findViewById(R.id.textIncidentStatus);
            priority = itemView.findViewById(R.id.textIncidentPriority);
            responder = itemView.findViewById(R.id.textIncidentResponder);
            created = itemView.findViewById(R.id.textIncidentCreated);
            updated = itemView.findViewById(R.id.textIncidentUpdated);
            mapButton = itemView.findViewById(R.id.buttonIncidentMap);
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

        // Only show the map button when this list was given a map listener.
        if (mapListener != null) {
            holder.mapButton.setVisibility(View.VISIBLE);
            holder.mapButton.setOnClickListener(v -> mapListener.onIncidentClick(incident));
        } else {
            holder.mapButton.setVisibility(View.GONE);
        }

        // Set the text for each incident field.
        holder.responder.setText(item.getResponderNames());
        holder.title.setText(incident.getTitle());
        holder.incidentId.setText("Incident ID: " + incident.getId());
        holder.location.setText(incident.getLocation());
        holder.type.setText(incident.getType().getDisplayValue());
        holder.status.setText(incident.getStatus().getDisplayValue());
        holder.created.setText(holder.itemView.getContext().getString(R.string.created_display) + formatTime(incident.getCreated()));
        holder.updated.setText(holder.itemView.getContext().getString(R.string.updated_display) + formatTime(incident.getUpdated()));
        String priority = incident.getPriority().getDisplayValue();

        //Setting priority and setting colors
        holder.priority.setText("Priority: " + priority);
        holder.priority.setTextSize(20);
        holder.priority.setTypeface(null, android.graphics.Typeface.BOLD);

        //set priority style depending on context
        IncidentStyles.StylePriority(holder.priority, incident.getPriority());
    }

    // Formats a timestamp for display, or "-" if it isn't set.
    private static String formatTime(Instant time) {
        return time == null ? "-" : TIME_FORMATTER.format(time);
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
     * Factory method to create adapter instances for incident recycle view with a map button
     * @param incidents list of incident to hold
     * @param listener function for on item click
     * @param mapListener function for the row's map button; null hides the button
     * @return adapter ready to set
     */
    public static IncidentAdapter CreateAdapter(List<Incident> incidents, OnIncidentClickListener listener,
                                                OnIncidentClickListener mapListener){

        //set up adapter
        IncidentAdapter adapter = new IncidentAdapter(listener, mapListener);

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