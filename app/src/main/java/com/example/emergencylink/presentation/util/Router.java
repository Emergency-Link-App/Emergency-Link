package com.example.emergencylink.presentation.util;

import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import android.app.Activity;
import android.content.Intent;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.presentation.view.FirstResponderActivity;
import com.example.emergencylink.presentation.view.MainActivity;

/**
 * Class to help with page navigation depending on user type
 */
public class Router {

    /**
     * Helper function. navigates to te relevant page depending on user type
     * for login and user creation
     * @param activity current activity
     * @param userType of the created user
     */
    public static void WelcomeRoute(Activity activity, UserType userType){
        Intent intent;

        switch (userType){
            case FirstResponder: intent = new Intent(activity, FirstResponderActivity.class);
                break;
            case Dispatcher: intent = new Intent(activity, MainActivity.class);
                break;
            default:  intent = new Intent(activity, UserType.class);
        }

        //perform route
        ActivityRoute(activity, intent, EmergencyLink.CAN_RETURN_TO_LOGIN);
    }

    /**
     * Route with intents
     * @param activity current activity
     * @param intent of the next page
     * @param addToStack true if you wan tto enable back navigation with device back button
     */
    public static void ActivityRoute(Activity activity, Intent intent, boolean addToStack){
        if(intent != null){
            activity.startActivity(intent);
            if (!addToStack) activity.finish();
        }
    }
}
