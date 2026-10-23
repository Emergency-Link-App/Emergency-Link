package com.example.emergencylink.presentation.components;

import com.example.emergencylink.objects.FirstResponder;

public class ResponderOption {
    private final FirstResponder responder;
    private final String label;

    public ResponderOption(FirstResponder responder){
        this.responder = responder;
        this.label = responder.getFullName();
    }
    public ResponderOption(String label){
        this.responder = null;
        this.label = label;
    }

    public FirstResponder getResponder() {return responder;}

    @Override
    public String toString(){return label;}
}
