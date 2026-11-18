package com.example.emergencylink.presentation.styles;

import android.view.View;

import com.example.emergencylink.R;

public class SpinnerStyles {

    /**
     * Apply background to an input depending on its error state
     * @param spinner to apply styles to
     * @param valid error state of the input
     */
    public static void StyleSpinnerContainer(View spinner, boolean valid){
        if(valid) spinner.setBackgroundResource(R.drawable.spinner_background);
        else spinner.setBackgroundResource(R.drawable.spinner_error);
    }
}
