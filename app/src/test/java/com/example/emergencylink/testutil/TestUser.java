package com.example.emergencylink.testutil;

import android.telecom.Call;

import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;

public class TestUser {
    public static Builder aUser()           { return new Builder(); }
    public static Builder aFirstResponder() {
        return new Builder().withCallStatus(CallStatus.Available).withIncidentType(IncidentType.FIRE);
    }
    public static Builder aNonResponder(UserType type) {
        return new Builder().withUserType(type).withCallStatus(null).withIncidentType(null);
    }

    public static final class Builder {
        private int id = 0;
        private String firstName = "Test";
        private String lastName = "Test";
        private String userName = "test";
        private String password = "test";
        private UserType userType = UserType.FirstResponder;
        private CallStatus callStatus = CallStatus.Available;
        private IncidentType incidentType = IncidentType.FIRE;

        private Builder() {}

        public Builder withId(int id)                  { this.id = id; return this; }
        public Builder withFirstName(String s)         { this.firstName = s; return this; }
        public Builder withLastName(String s)          { this.lastName = s; return this; }
        public Builder withPassword(String s)           {this.password = s;return this;}
        public Builder withUserType(UserType t)        { this.userType = t; return this; }
        public Builder withCallStatus(CallStatus s)    { this.callStatus = s; return this; }
        public Builder withIncidentType(IncidentType t){ this.incidentType = t; return this; }

        public Builder available()   { return withCallStatus(CallStatus.Available); }
        public Builder responding()  { return withCallStatus(CallStatus.Responding); }
        public Builder unavailable() { return withCallStatus(CallStatus.Unavailable); }

        public User build() {
            return User.FromRecord(id, firstName, lastName, userName,password,userType, callStatus, incidentType);
        }
    }
}

