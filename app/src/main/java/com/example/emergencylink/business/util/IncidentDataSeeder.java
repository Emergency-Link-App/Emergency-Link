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

/**
 * Adds sample incidents to an empty database so the app has data to show during development.
 * The incidents are created through the dispatch service, as the first dispatcher found.
 * Users must be seeded before this runs.
 */
public class IncidentDataSeeder {
    /**
     * Seeds the sample incidents only if no incidents are stored yet.
     *
     * @param service used to check whether any incidents exist
     * @param dispatch used to create the sample incidents
     * @param userService used to find the dispatcher the incidents are created as
     */
    public static void seedIfEmpty(IncidentService service, DispatchService dispatch, UserService userService){
        if(service.getAll().isEmpty()){
            seedIncidents(dispatch, userService);
        }
    }

    /**
     * Creates three sample incidents (fire, medical and police) using the first dispatcher as the
     * acting user. None of the incidents have responders assigned.
     *
     * @param service used to create the incidents
     * @param userService used to look up the dispatcher
     * @throws IndexOutOfBoundsException if there are no dispatchers stored
     */
    private static void seedIncidents(DispatchService service, UserService userService){
        ArrayList<User> dispatchers = (ArrayList<User>) userService.findUsers(UserType.Dispatcher, null,null);
        User dispatcher = dispatchers.get(0);
        SessionToken token = new SessionToken(dispatcher.getId(), dispatcher.getUserName(),dispatcher.getFirstName(),
                dispatcher.getLastName(), dispatcher.getUserType());
        service.createIncident(new Incident(0,"Fire at Home","Small house fire started in Kitchen",
                        "151 GREENWAY CRES E Unit 58", IncidentStatus.NEW, IncidentType.FIRE,IncidentPriority.CRITICAL),
                token);
        service.createIncident(new Incident(0,"Heart Attack","Man 60s suffering potential heart attack",
                        "917 ABERDEEN AVE", IncidentStatus.NEW, IncidentType.EMT,IncidentPriority.HIGH),
                token);
        service.createIncident(new Incident(0,"Man With Knife","Man seen wandering knife",
                        "22 PINTAIL PT", IncidentStatus.NEW, IncidentType.POLICE,IncidentPriority.HIGH),
                token);
    }
}