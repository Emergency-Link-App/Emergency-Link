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

public class UnitDataSeeder {
    public static void seedIfEmpty(UnitService unitService, UserService userService){
        if(unitService.getAll().isEmpty()){
            seedUnits(unitService, userService);
        }
    }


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
        Unit fireUnit = new Unit(0,"Fire Unit 1", IncidentType.FIRE,"321 South Park Avenue");
        if(fireFighter !=null){
            fireUnit.addAssignedResponder(fireFighter.getId());
        }
        Unit emtUnit =  new Unit(0,"Medical Team 1", IncidentType.EMT,"925 Bison Drive");
        if(emt!=null){
            emtUnit.addAssignedResponder(emt.getId());
        }

        Unit leoUnit =  new Unit(0,"Police Unit 99", IncidentType.POLICE,"65 6th Ave");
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
