package com.example.emergencylink.presentation.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.presentation.viewModels.UnitListItems;

import java.util.ArrayList;
import java.util.List;

public class UnitAdapter extends RecyclerView.Adapter<UnitAdapter.UnitViewHolder> {
    // Stores the responders to display.
    private final List<UnitListItems> units = new ArrayList<>();
    private final OnUnitClickListener listener;

    public UnitAdapter(OnUnitClickListener listener) {
        this.listener = listener;
    }

    public static class UnitViewHolder extends RecyclerView.ViewHolder {
        TextView name;
        TextView id;
        TextView type;
        TextView location;
        TextView responder;

        public UnitViewHolder(@NonNull View itemView) {
            super(itemView);

            name = itemView.findViewById(R.id.textUnitName);
            id = itemView.findViewById(R.id.textUnitId);
            type = itemView.findViewById(R.id.textUnitIncidentType);
            location = itemView.findViewById(R.id.textUnitLocation);
            responder = itemView.findViewById(R.id.textUnitResponder);
        }
    }

    // Creates a new row using the user item layout.
    @NonNull
    @Override
    public UnitAdapter.UnitViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_unit, parent, false);

        return new UnitAdapter.UnitViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UnitAdapter.UnitViewHolder holder, int position) {
        UnitListItems unitListItems = units.get(position);
        Unit unit = unitListItems.getUnit();

        holder.itemView.setOnClickListener(
                view -> listener.onUnitClick(unit)
        );

        holder.name.setText(unit.getUnitName());
        holder.id.setText("Id: " + unit.getId());

        holder.type.setVisibility(View.VISIBLE);

        IncidentType type = unit.getUnitType();
        holder.type.setText("Type: "
                + (type == null ? "Not set" : type.getDisplayValue()));

        String assignedLocation = unit.getAssignedLocation();
        holder.location.setText("Location: "
                + (assignedLocation == null || assignedLocation.trim().isEmpty()
                ? "Not set" : assignedLocation));

        holder.responder.setText(unitListItems.getResponderNames());
    }

    // Returns the total number of units.
    @Override
    public int getItemCount() {
        return units.size();
    }

    // Replaces the displayed list with the latest data.
    public void setUnits(List<UnitListItems> newUnits) {
        units.clear();
        units.addAll(newUnits);
        notifyDataSetChanged();
    }
}
