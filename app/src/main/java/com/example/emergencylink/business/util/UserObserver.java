package com.example.emergencylink.business.util;

import com.example.emergencylink.objects.User;

/**
 * Implemented by anything that wants to be told when a user has been saved(Updated);
 */
public interface UserObserver {

    /**
     * Called after a user was saved successfully. This includes call status changes, such as
     * a first responder going from Available to Responding.
     * @param user the user as it was saved
     */
    void onUserUpdated(User user);
}