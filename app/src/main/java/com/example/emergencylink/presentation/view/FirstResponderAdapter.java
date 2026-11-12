package com.example.emergencylink.presentation.view;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.User;

import java.util.ArrayList;
import java.util.List;

// Adapter connects first responder data to the RecyclerView.
public class FirstResponderAdapter
        extends RecyclerView.Adapter<FirstResponderAdapter.ResponderViewHolder> {

    // Stores the responders to display.
    private final List<User> responders = new ArrayList<>();

    // Holds references to the views in one row.
    public static class ResponderViewHolder extends RecyclerView.ViewHolder {
        TextView name;
        TextView id;
        TextView type;
        TextView status;

        public ResponderViewHolder(@NonNull View itemView) {
            super(itemView);

            name = itemView.findViewById(R.id.textResponderName);
            id = itemView.findViewById(R.id.textResponderId);
            type = itemView.findViewById(R.id.textResponderType);
            status = itemView.findViewById(R.id.textResponderStatus);
        }
    }

    // Creates a new row using the first responder item layout.
    @NonNull
    @Override
    public ResponderViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_first_responder, parent, false);

        return new ResponderViewHolder(view);
    }

    // Displays a responder's information in the row.
    @Override
    public void onBindViewHolder(@NonNull ResponderViewHolder holder, int position) {
        User responder = responders.get(position);

        holder.name.setText(responder.getFullName());
        holder.id.setText("Id: " + responder.getId());

        // Type and status can be null if the responder details were never set.
        IncidentType type = responder.getIncidentType();
        holder.type.setText("Type: "
                + (type == null ? "Not set" : type.getDisplayValue()));

        CallStatus status = responder.getCallStatus();
        holder.status.setText("Status: "
                + (status == null ? "Not set" : status.getDisplayValue()));

        // Color the status so availability is easy to scan.
        if (status == CallStatus.Available) {
            holder.status.setTextColor(Color.parseColor("#2E7D32"));
        } else if (status == CallStatus.Responding) {
            holder.status.setTextColor(Color.parseColor("#EF6C00"));
        } else {
            holder.status.setTextColor(Color.DKGRAY);
        }
    }

    // Returns the total number of responders.
    @Override
    public int getItemCount() {
        return responders.size();
    }

    // Replaces the displayed list with the latest data.
    public void setResponders(List<User> newResponders) {
        responders.clear();
        responders.addAll(newResponders);
        notifyDataSetChanged();
    }
}