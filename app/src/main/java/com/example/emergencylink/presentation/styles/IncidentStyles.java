package com.example.emergencylink.presentation.styles;

import android.widget.TextView;

import com.example.emergencylink.objects.IncidentPriority;

public class IncidentStyles {

    /**
     * styles the incident priority based on its value
     * @param view text view containing incident priority
     * @param priority current incident priority
     */
    public static void StylePriority(TextView view, IncidentPriority priority){
        view.setTextColor(android.graphics.Color.parseColor(priority.getColor()));
    }
}
