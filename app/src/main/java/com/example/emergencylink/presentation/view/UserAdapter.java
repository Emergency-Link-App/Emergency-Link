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
import com.example.emergencylink.objects.UserType;

import java.util.ArrayList;
import java.util.List;

// Adapter connects user data to the RecyclerView.
public class UserAdapter
        extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    // Stores the responders to display.
    private final List<User> users = new ArrayList<>();

    // Holds references to the views in one row.
    public static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView name;
        TextView username;
        TextView role;
        TextView id;
        TextView type;
        TextView status;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);

            name = itemView.findViewById(R.id.textUserName);
            username = itemView.findViewById(R.id.textUserLoginName);
            role = itemView.findViewById(R.id.textUserRole);
            id = itemView.findViewById(R.id.textUserId);
            type = itemView.findViewById(R.id.textResponderType);
            status = itemView.findViewById(R.id.textResponderStatus);
        }
    }

    // Creates a new row using the user item layout.
    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user, parent, false);

        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = users.get(position);

        holder.name.setText(user.getFullName());
        String userName = user.getUserName();
        holder.username.setText("Username: "
                + (userName == null || userName.isEmpty() ? "Not set" : userName));
        holder.role.setText("Role: " + getRoleLabel(user.getUserType()));
        holder.id.setText("Id: " + user.getId());

        // Type and status only exist for first responders.
        if (user.getUserType() == UserType.FirstResponder) {
            holder.type.setVisibility(View.VISIBLE);
            holder.status.setVisibility(View.VISIBLE);

            IncidentType type = user.getIncidentType();
            holder.type.setText("Type: "
                    + (type == null ? "Not set" : type.getDisplayValue()));

            CallStatus status = user.getCallStatus();
            holder.status.setText("Status: "
                    + (status == null ? "Not set" : status.getDisplayValue()));

            if (status == CallStatus.Available) {
                holder.status.setTextColor(Color.parseColor("#2E7D32"));
            } else if (status == CallStatus.Responding) {
                holder.status.setTextColor(Color.parseColor("#EF6C00"));
            } else {
                holder.status.setTextColor(Color.DKGRAY);
            }
        } else {
            holder.type.setVisibility(View.GONE);
            holder.status.setVisibility(View.GONE);
        }
    }

    // Turns a UserType into readable text (FirstResponder -> "First Responder").
    private String getRoleLabel(UserType userType) {
        if (userType == null) {
            return "Unknown";
        }

        switch (userType) {
            case FirstResponder:
                return "First Responder";
            default:
                return userType.name();
        }
    }
    // Returns the total number of responders.
    @Override
    public int getItemCount() {
        return users.size();
    }

    // Replaces the displayed list with the latest data.
    public void setUsers(List<User> newResponders) {
        users.clear();
        users.addAll(newResponders);
        notifyDataSetChanged();
    }
}