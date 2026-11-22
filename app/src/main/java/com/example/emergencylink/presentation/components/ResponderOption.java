package com.example.emergencylink.presentation.components;

import com.example.emergencylink.objects.User;

/**
 * Helper class for selecting a irst responder for the list of first responders in a recycler view
 */
public class ResponderOption {
    private final User responder;
    private final String label;

    public ResponderOption(User responder){
        this.responder = responder;
        this.label = responder.getFullName();
    }
    public ResponderOption(String label){
        this.responder = null;
        this.label = label;
    }

    public User getResponder() {return responder;}

    @Override
    public String toString(){return label;}
}
