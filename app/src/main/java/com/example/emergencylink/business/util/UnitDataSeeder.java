package com.example.emergencylink.business.util;

import com.example.emergencylink.Exceptions.InvalidUnitException;
import com.example.emergencylink.business.services.UnitService;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;

import java.util.ArrayList;

/**
 * Adds sample units (fire, medical and police) to an empty database so the app has data to show
 * during development. Each unit gets one available responder of its own type, so users must be
 * seeded before this runs.
 */
public class UnitDataSeeder {
    /**
     * Seeds the sample units only if no units are stored yet.
     *
     * @param unitService used to check for existing units and to add the new ones
     * @param userService used to find responders to assign
     */
    public static void seedIfEmpty(UnitService unitService, UserService userService){
        if(unitService.getAll().isEmpty()){
            seedUnits(unitService, userService);
        }
    }


    /**
     * Creates a fire, medical and police unit and assigns the first available responder of the
     * matching type to each. If no such responder exists, that unit is created without one.
     * The units are added one at a time, so a failure part way through leaves the earlier units saved.
     *
     * @param unitService used to add the units
     * @param userService used to look up available responders
     * @throws IllegalStateException if the service rejects any of the seed units
     */
    private static void seedUnits(UnitService unitService, UserService userService){
        User fireFighter = null;
        User emt = null;
        User leo = null;
        ArrayList<User> fireFighters = (ArrayList<User>)userService.findUsers(UserType.FirstResponder, CallStatus.Available, IncidentType.FIRE);
        ArrayList<User> emts = (ArrayList<User>)userService.findUsers(UserType.FirstResponder, CallStatus.Available, IncidentType.EMT);
        ArrayList<User> leos = (ArrayList<User>)userService.findUsers(UserType.FirstResponder, CallStatus.Available, IncidentType.POLICE);

        //Get existing responders for each type
        if(!fireFighters.isEmpty()){
            fireFighter = fireFighters.get(0);
        }
        if(!emts.isEmpty()){
            emt = emts.get(0);
        }
        if(!leos.isEmpty()){
            leo = leos.get(0);
        }

        //Create units and assign a responder if they exist.
        Unit fireUnit = new Unit(0,"Fire Unit 1", IncidentType.FIRE,"321 South Park Avenue", CallStatus.Available);
        if(fireFighter !=null){
            fireUnit.addAssignedResponder(fireFighter.getId());
        }
        Unit emtUnit =  new Unit(0,"Medical Team 1", IncidentType.EMT,"925 Bison Drive", CallStatus.Available);
        if(emt!=null){
            emtUnit.addAssignedResponder(emt.getId());
        }

        Unit leoUnit =  new Unit(0,"Police Unit 99", IncidentType.POLICE,"65 6th Ave", CallStatus.Available);
        if(leo!=null){
            leoUnit.addAssignedResponder(leo.getId());
        }


        try {
            unitService.add(fireUnit);
            unitService.add(emtUnit);
            unitService.add(leoUnit);
        } catch (InvalidUnitException e) {
            throw new IllegalStateException("Unit seed data is invalid: " + e.getMessage(), e);
        }

    }

}