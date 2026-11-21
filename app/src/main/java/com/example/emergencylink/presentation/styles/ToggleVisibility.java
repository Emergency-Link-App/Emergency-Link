package com.example.emergencylink.presentation.styles;

import android.view.View;

/**
 * class to toggle the visibility of a view in display
 */
public class ToggleVisibility {
    /**
     * toggle the visibility of a view depending on condition
     * @param view ref to view to display
     * @param isVisible condition to display or hide view
     */
    public static void Toggle(View view, boolean isVisible){
        if(isVisible) view.setVisibility(View.VISIBLE);
        else view.setVisibility(View.GONE);
    }
}
