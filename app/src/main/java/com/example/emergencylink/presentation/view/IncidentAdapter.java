package com.example.emergencylink.presentation.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emergencylink.R;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.objects.FirstResponder;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.presentation.viewModels.IncidentListViewModel;

import java.util.ArrayList;
import java.util.List;

// Adapter connects incident data to the RecyclerView.
public class IncidentAdapter extends RecyclerView.Adapter<IncidentAdapter.IncidentViewHolder> {
    // Stores the incidents to display.
    private final List<Incident> incidents = new ArrayList<>();
    private final UserService userService;
    public IncidentAdapter(IncidentListViewModel viewModel) {
        this.userService = viewModel.getUserService();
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
        Incident incident = incidents.get(position);
        //Get the responder
        List<Integer> responderIds = incident.getAssignedResponders();

        if (responderIds.isEmpty()) {
            holder.responder.setText("Assigned responders: Unassigned");
        } else {
            StringBuilder names = new StringBuilder("Assigned responders: ");

            for (int i = 0; i < responderIds.size(); i++) {
                User user = userService.getById(responderIds.get(i));

                if (user instanceof FirstResponder) {
                    if (names.length() > "Assigned responders: ".length()) {
                        names.append(", ");
                    }

                    // Replace getName() if your User class uses a different getter.
                    names.append(user.getFullName());
                }
            }

            if (names.length() == "Assigned responders: ".length()) {
                names.append("No responder details available");
            }

            holder.responder.setText(names.toString());
        }

        // Set the text for each incident field.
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
    public void setIncidents(List<Incident> newIncidents) {
        incidents.clear();                 // Remove old incidents.
        incidents.addAll(newIncidents);    // Add the updated incidents.
        notifyDataSetChanged();             // Refresh the RecyclerView.
    }
}