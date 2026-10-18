package com.example.emergencylink.business;

import com.example.emergencylink.Exceptions.IdAlreadyExists;
import com.example.emergencylink.business.services.Service;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.objects.Admin;
import com.example.emergencylink.objects.Civilian;
import com.example.emergencylink.objects.FirstResponder;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.Manager;
import com.example.emergencylink.objects.User;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class UserServiceTest {

    private final User goodCivilian = new Civilian(100, "John", "Smith");
    private final User goodAdmin = new Admin(101, "Sam", "Picker");
    private final User goodFirstResponder = new FirstResponder(102, "Jessica", "Harrington", IncidentType.EMT);
    private final User goodManager = new Manager(103, "Oblong", "Head");


    /**
     * Test if proper users can be added to persistence reliably
     */
    @Test
    public void addGoodUserTest(){
        Service<User> userService = new UserService();

        //empty list
        assertEquals(0, userService.getAll().size());

        userService.add(goodCivilian);

        //add 1 user
        assertEquals(1, userService.getAll().size());

        userService.add(goodAdmin);
        userService.add(goodFirstResponder);
        userService.add(goodManager);

        //add multiple user
        assertEquals(4, userService.getAll().size());

    }

    /**
     * Test if duplicate userIds are not added to persistence
     */
    @Test
    public void addUserSameId(){
        Service<User> userService = new UserService();

        //same ID as goodCivilian
        User badCivilian = new Civilian(100, "John", "Connor");

        //empty list
        assertEquals(0, userService.getAll().size());

        userService.add(goodCivilian);

        assertThrows(IdAlreadyExists.class, () ->{userService.add(badCivilian);});
    }
}
