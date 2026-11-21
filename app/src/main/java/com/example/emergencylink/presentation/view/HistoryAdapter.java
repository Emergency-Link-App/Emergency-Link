package com.example.emergencylink.presentation.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.HistoryItem;
import com.example.emergencylink.presentation.viewModels.HistoryListItem;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

// Adapter connects history items to the RecyclerView.
public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());

    // Stores the history items to display.
    private final List<HistoryListItem> items = new ArrayList<>();

    // Holds references to the views in one row.
    public static class HistoryViewHolder extends RecyclerView.ViewHolder {
        TextView actionType;
        TextView userId;
        TextView userName;
        TextView dateTime;
        TextView description;

        public HistoryViewHolder(@NonNull View itemView){
            super(itemView);
            actionType = itemView.findViewById(R.id.ActionType);
            userId = itemView.findViewById(R.id.userId);
            userName = itemView.findViewById(R.id.userName);
            dateTime = itemView.findViewById(R.id.dateTime);
            description = itemView.findViewById(R.id.description);
        }
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position){
        HistoryListItem listItem = items.get(position);
        HistoryItem item = listItem.getHistoryItem();

        holder.actionType.setText("Action: " + item.getType().name());
        holder.userId.setText("User ID: " + item.getUserId());
        holder.userName.setText("User: " + listItem.getUserName());
        holder.dateTime.setText("Date & Time: " +
                (item.getDateTime() == null ? "-" : FORMATTER.format(item.getDateTime())));
        holder.description.setText(item.getDescription()==null? " - ": item.getDescription());
    }

    @Override
    public int getItemCount(){
        return items.size();
    }

    // Replaces the displayed list with the latest data.
    public void setItems(List<HistoryListItem> newItems){
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }
}
