package com.example.emergencylink.presentation.styles;

import androidx.lifecycle.MutableLiveData;

public class ErrorMessageStyles {

    /**
     * after each failed validation, update fields accordingly
     * @param errorMsg from validation
     * @param key to check error message against
     * @param observer observer to update
     */
    public static void StyleErrorMessage(String errorMsg, String key, MutableLiveData<Boolean> observer){
        if(errorMsg.toLowerCase().contains(key)) observer.setValue(false);
        else observer.setValue(true);
    }
}
