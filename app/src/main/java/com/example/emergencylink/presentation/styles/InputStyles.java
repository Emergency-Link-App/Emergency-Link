package com.example.emergencylink.presentation.styles;

import android.widget.EditText;

import com.example.emergencylink.Exceptions.ValidationException;
import com.example.emergencylink.R;

/**
 * Class to apple basic styling to inputs
 */
public class InputStyles {

    /**
     * Apply background to an input depending on its error state
     * @param input to apply styles to
     * @param valid error state of the input
     */
    public static void StyleInputContainer(EditText input, boolean valid){
        if(valid) {
            input.setBackgroundResource(R.drawable.input_background);
            input.setError("error");
        }
        else {
            input.setBackgroundResource(R.drawable.input_error);
            input.setError(null);
        }
    }
}
