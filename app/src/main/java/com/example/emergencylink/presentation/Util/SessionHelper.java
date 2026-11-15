package com.example.emergencylink.presentation.Util;

import android.app.Activity;
import android.content.Intent;

import com.example.emergencylink.objects.SessionToken;

public class SessionHelper {

    /**
     * Get the session token that was passed from the previous page
     * @param activity the activity that is currently running
     * @return session token that was passed from previous activity
     */
    public static SessionToken GetSession(Activity activity){

        SessionToken token;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            token = activity.getIntent().getSerializableExtra(SessionToken.KEY, SessionToken.class);
        } else {
            token = (SessionToken) activity.getIntent().getSerializableExtra(SessionToken.KEY);
        }

        return token;
    }

    public static void RouteWithSessionToken(Activity activity, Intent intent, SessionToken token){
        intent.putExtra(SessionToken.KEY, token);
        activity.startActivity(intent);
    }

    public static void RouteWithSessionTokenNoStack(Activity activity, Intent intent, SessionToken token){
        RouteWithSessionToken(activity, intent, token);
        activity.finish();
    }
}
