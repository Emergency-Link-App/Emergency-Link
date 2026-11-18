package com.example.emergencylink.presentation.styles;

import android.widget.EditText;

import com.example.emergencylink.Exceptions.ValidationException;
import com.example.emergencylink.R;

/**
 * Class to apple basic styling to inputs
 */
public class InputStyles {

    /**
     * Get the error message for a particular field and set it if it exists
     * @param key of error that is being searched for
     * @param errorMsg received from validator
     */
    public static void SetInputError(boolean isValid, String key, String errorMsg, EditText element){

        if(!isValid && errorMsg != null){
            String[] errors = errorMsg.split(ValidationException.DELIMITER);

            //find the error for this key and set the error state of the field
            for(String error : errors){
                if(error.trim().toLowerCase().contains(key)) {
                    element.setError(error.trim());
                }
            }
            // reset the error state of the field
        }else element.setError(null);
    }

    /**
     * Apply background to an input depending on its error state
     * @param input to apply styles to
     * @param valid error state of the input
     */
    public static void StyleInputContainer(EditText input, boolean valid){
        if(valid) input.setBackgroundResource(R.drawable.input_background);
        else input.setBackgroundResource(R.drawable.input_error);
    }
}
