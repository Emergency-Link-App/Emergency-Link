package com.example.emergencylink.persistence.testutil;

import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * This class helps us quickly build test incidents for testing the SQL repositories
 */
public class TestIncident {
    public static Builder anIncident(){ return new Builder();}

    public static final class Builder{
        private int id = 0;
        private String title = "Title";
        private String description = "Description";
        private String location = "Location";
        private IncidentStatus status = IncidentStatus.NEW;
        private IncidentType type = IncidentType.FIRE;
        private IncidentPriority priority = IncidentPriority.HIGH;
        private final ArrayList<Integer> assignedUnits = new ArrayList<>();

        private Builder(){}

        public Builder withId(int id){this.id = id; return this;}
        public Builder withTitle(String title){this.title = title; return this;}
        public Builder withLocation(String location){ this.location=location ; return this;}
        public Builder withStatus(IncidentStatus status){this.status = status; return this;}
        public Builder withIncidentType(IncidentType type){this.type = type; return this;}
        public Builder withPriority(IncidentPriority priority){this.priority = priority; return this;}
        public Builder withAssignedUnit(int unitId){this.assignedUnits.add(unitId); return this;}
        public Builder withAssignedUnits(Integer... unitIds){this.assignedUnits.addAll(Arrays.asList(unitIds)); return this;}

        public Incident build(){
            Incident incident = new Incident(id,title,description,location,status,type,priority);
            for (int unitId : assignedUnits) incident.addAssignedUnit(unitId);
            return incident;
        }
    }
}