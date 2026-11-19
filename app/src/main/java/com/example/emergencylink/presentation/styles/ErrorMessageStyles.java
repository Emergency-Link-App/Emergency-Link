package com.example.emergencylink.presentation.styles;

import androidx.lifecycle.MutableLiveData;

public class ErrorMessageStyles {

    /**
     * after each failed validation, update fields accordingly
     * @param errorMsg from validation
     * @param key to check error message against
     * @param observer observer to update
     */
    public static void StyleErrorMessageBool(String errorMsg, String key, MutableLiveData<Boolean> observer){
        if(errorMsg.toLowerCase().contains(key)) observer.setValue(false);
        else observer.setValue(true);
    }

    /**
     * after each failed validation, update fields accordingly
     * @param errorMsg from validation
     * @param key to check error message against
     * @param observer observer to update
     */
    public static void StyleErrorMessageStr(String errorMsg, String key, MutableLiveData<String> observer){
        if(errorMsg.toLowerCase().contains(key)) observer.setValue("error");
        else observer.setValue(null);
    }
}
