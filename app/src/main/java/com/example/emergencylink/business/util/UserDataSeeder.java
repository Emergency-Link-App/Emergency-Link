package com.example.emergencylink.business.util;

import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;

public class UserDataSeeder {

    public static void seedIfEmpty(UserService userService){
        if(userService.getAll().isEmpty()){
            seedUsers(userService);
        }
    }

    private static void seedUsers(UserService userService){
        userService.add(User.FromRecord(0,"Pan","Rogers","PRogers", "test",UserType.FirstResponder
                ,CallStatus.Available, IncidentType.POLICE));
        userService.add(User.FromRecord(0,"Lilly","Smith","LSMITH", "test",UserType.FirstResponder
                ,CallStatus.Available, IncidentType.EMT));
        userService.add(User.FromRecord(0,"Bobby","Hill","BHill", "test",UserType.FirstResponder
                ,CallStatus.Available, IncidentType.FIRE));
        userService.add(User.FromRecord(0,"Hank","Hill","dispatch", "test",UserType.Dispatcher
                ,null, null));
        userService.add(User.FromRecord(0,"Tim","Allen","firstR", "test",UserType.FirstResponder
                ,CallStatus.Available, IncidentType.FIRE));

    }
}
