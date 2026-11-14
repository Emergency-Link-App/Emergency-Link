package com.example.emergencylink.objects;

/**
 * This class represents the responder details for a first responder.
 */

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
    public void setType(IncidentType type){this.type = type;}
}
