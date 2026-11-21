
package com.example.emergencylink.presentation.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.User;

import java.util.ArrayList;
import java.util.List;

public class FirstResponderAdapter
        extends RecyclerView.Adapter<FirstResponderAdapter.ResponderViewHolder> {

    private final List<User> responders = new ArrayList<>();
    private final List<User> selectedResponders = new ArrayList<>();

    public static class ResponderViewHolder extends RecyclerView.ViewHolder {

        CheckBox checkBox;

        public ResponderViewHolder(@NonNull View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.checkBoxResponder);
        }
    }

    @NonNull
    @Override
    public ResponderViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_responder_checkbox, parent, false);

        return new ResponderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ResponderViewHolder holder, int position) {

        User responder = responders.get(position);

        // Remove the old listener before setting the checkbox state.
        holder.checkBox.setOnCheckedChangeListener(null);

        holder.checkBox.setText(responder.getFullName());

        holder.checkBox.setChecked(
                containsResponder(responder.getId())
        );

        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {

            if (isChecked) {
                if (!containsResponder(responder.getId())) {
                    selectedResponders.add(responder);
                }
            } else {
                removeResponder(responder.getId());
            }
        });
    }

    @Override
    public int getItemCount() {
        return responders.size();
    }

    public void setResponders(List<User> newResponders) {
        responders.clear();
        responders.addAll(newResponders);
        notifyDataSetChanged();
    }

    public void setSelectedResponders(List<User> selected) {
        selectedResponders.clear();
        selectedResponders.addAll(selected);
        notifyDataSetChanged();
    }

    public List<User> getSelectedResponders() {
        return new ArrayList<>(selectedResponders);
    }

    private boolean containsResponder(int responderId) {
        for (User user : selectedResponders) {
            if (user.getId() == responderId) {
                return true;
            }
        }

        return false;
    }

    private void removeResponder(int responderId) {
        for (int i = 0; i < selectedResponders.size(); i++) {
            if (selectedResponders.get(i).getId() == responderId) {
                selectedResponders.remove(i);
                return;
            }
        }
    }
}
