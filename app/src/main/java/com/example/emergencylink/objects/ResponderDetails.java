package com.example.emergencylink.objects;

import android.telecom.Call;

public class ResponderDetails {
    private IncidentType type;
    private CallStatus status;

    public ResponderDetails(IncidentType type, CallStatus status){
        this.type = type;
        this.status = status;
    }

    public IncidentType getType(){return this.type;}
    public CallStatus getStatus(){return this.status;}
    public void setSetatus(CallStatus status){this.status = status;}
}
