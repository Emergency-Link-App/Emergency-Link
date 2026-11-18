package com.example.emergencylink.presentation.styles;

import android.view.View;
import android.widget.TextView;

/**
 * class to toggle the visibility of a view in display
 */
public class ToggleVisibility {
    /**
     * display the no incident prompt if there are no incidents assigned
     * @param view ref to prompt to display
     * @param isVisible true if there are no incidents
     */
    public static void Toggle(TextView view, boolean isVisible){
        if(isVisible) view.setVisibility(View.VISIBLE);
        else view.setVisibility(View.GONE);
    }
}
