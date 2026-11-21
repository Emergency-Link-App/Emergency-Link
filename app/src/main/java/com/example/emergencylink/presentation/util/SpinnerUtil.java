package com.example.emergencylink.presentation.util;

import android.widget.ArrayAdapter;
import android.widget.Spinner;

import java.util.Objects;

/**
 * util class that helps with all things spinners
 */
public class SpinnerUtil {

    /**
     * sets up a spinner using an enum
     * @param enumClass enum class to display
     * @param spinner ref to spinner view
     * @param <T> enum class to display
     */
    public static <T extends Enum<T>> void InitializeSpinner(Class<T> enumClass, Spinner spinner){

        // Create an ArrayAdapter using the enum type
        ArrayAdapter<T> adapter = new ArrayAdapter<>(spinner.getContext()
                , android.R.layout.simple_spinner_item
                , Objects.requireNonNull(enumClass.getEnumConstants()));

        // Specify the layout to use when the list of choices appears. (default android)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        // Apply the adapter to the spinner.
        spinner.setAdapter(adapter);
    }
}
