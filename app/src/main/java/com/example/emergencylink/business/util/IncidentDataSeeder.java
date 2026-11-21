package com.example.emergencylink.business.util;

import com.example.emergencylink.business.services.DispatchService;
import com.example.emergencylink.business.services.IncidentService;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;

import java.util.ArrayList;

public class IncidentDataSeeder {
    public static void seedIfEmpty(IncidentService service, DispatchService dispatch, UserService userService){
        if(service.getAll().isEmpty()){
            seedIncidents(dispatch, userService);
        }
    }

    private static void seedIncidents(DispatchService service, UserService userService){
        ArrayList<User> dispatchers = (ArrayList<User>) userService.findUsers(UserType.Dispatcher, null,null);
        User dispatcher = dispatchers.get(0);
        SessionToken token = new SessionToken(dispatcher.getId(), dispatcher.getUserName(),dispatcher.getFirstName(),
                dispatcher.getLastName(), dispatcher.getUserType());
        service.createIncident(new Incident(0,"Fire at Home","Small house fire started in Kitchen",
                "123 Faux Lane", IncidentStatus.NEW, IncidentType.FIRE,IncidentPriority.CRITICAL),
                token);
        service.createIncident(new Incident(0,"Heart Attack","Man 60s suffering potential heart attack",
                "Sesame Street", IncidentStatus.NEW, IncidentType.EMT,IncidentPriority.HIGH),
                token);
        service.createIncident(new Incident(0,"Man With Knife","Man seen wandering knife",
                "Exchange District", IncidentStatus.NEW, IncidentType.POLICE,IncidentPriority.HIGH),
                token);
    }
}
