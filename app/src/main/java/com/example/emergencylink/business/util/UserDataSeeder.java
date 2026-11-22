package com.example.emergencylink.business.util;

import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;

/**
 * Adds sample users (four first responders and one dispatcher) to an empty database so the app
 * can be logged into during development. Every seeded user has the password "test".
 * This should run before the other seeders, which depend on these users.
 */
public class UserDataSeeder {

    /**
     * Seeds the sample users only if no users are stored yet.
     *
     * @param userService used to check for existing users and to add the new ones
     */
    public static void seedIfEmpty(UserService userService){
        if(userService.getAll().isEmpty()){
            seedUsers(userService);
        }
    }

    /**
     * Adds the sample users. All first responders start out Available.
     *
     * @param userService used to add the users
     */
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