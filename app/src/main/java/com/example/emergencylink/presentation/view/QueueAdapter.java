package com.example.emergencylink.presentation.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.QueueEntry;
import com.example.emergencylink.presentation.styles.IncidentStyles;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Adapter that shows the incident queue, one row per waiting incident, in the order given.
 */
public class QueueAdapter extends RecyclerView.Adapter<QueueAdapter.QueueViewHolder> {

    private final List<QueueEntry> entries = new ArrayList<>();
    private final OnIncidentClickListener listener;

    /**
     * Creates the adapter.
     * @param listener called with the incident when a row is tapped
     */
    public QueueAdapter(OnIncidentClickListener listener) {
        this.listener = listener;
    }

    /** Holds references to the views in one row. */
    public static class QueueViewHolder extends RecyclerView.ViewHolder {
        final TextView position;
        final TextView title;
        final TextView location;
        final TextView type;
        final TextView priority;
        final TextView wait;

        public QueueViewHolder(@NonNull View itemView) {
            super(itemView);
            position = itemView.findViewById(R.id.textQueuePosition);
            title = itemView.findViewById(R.id.textQueueTitle);
            location = itemView.findViewById(R.id.textQueueLocation);
            type = itemView.findViewById(R.id.textQueueType);
            priority = itemView.findViewById(R.id.textQueuePriority);
            wait = itemView.findViewById(R.id.textQueueWait);
        }
    }

    @NonNull
    @Override
    public QueueViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_queue, parent, false);
        return new QueueViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull QueueViewHolder holder, int index) {
        QueueEntry entry = entries.get(index);
        Incident incident = entry.getIncident();

        holder.itemView.setOnClickListener(v -> listener.onIncidentClick(incident));
        holder.position.setText("#" + entry.getPosition());
        holder.title.setText(incident.getTitle());
        holder.location.setText(incident.getLocation());
        holder.type.setText(incident.getType().getDisplayValue());
        holder.priority.setText("Priority: " + incident.getPriority().getDisplayValue());
        IncidentStyles.StylePriority(holder.priority, incident.getPriority());
        holder.wait.setText("Estimated wait: " + formatWait(entry.getEstimatedWait()));
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    /**
     * Replaces the displayed queue.
     * @param newEntries the queue, already in display order
     */
    public void setEntries(List<QueueEntry> newEntries) {
        entries.clear();
        entries.addAll(newEntries);
        notifyDataSetChanged();
    }

    /**
     * Turns an estimated wait into short text for a row.
     * @param wait the estimate; null means there are no units with first responders at all
     * @return "No units available", "Unit available now", "Under 1 min", "About 45 min" or
     *         "About 1 h 30 min"
     */
    public static String formatWait(Duration wait) {
        if (wait == null) return "No units available";
        if (wait.isZero()) return "Unit available now";

        long totalMinutes = wait.toMinutes();
        if (totalMinutes < 1) return "Under 1 min";
        if (totalMinutes < 60) return "About " + totalMinutes + " min";

        long hours = totalMinutes / 60;
        long minutes = totalMinutes % 60;
        return minutes == 0
                ? "About " + hours + " h"
                : "About " + hours + " h " + minutes + " min";
    }
}