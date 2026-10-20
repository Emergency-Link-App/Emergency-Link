package com.example.emergencylink.business;

import com.example.emergencylink.Exceptions.IdAlreadyExists;
import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.Exceptions.UserTypeMismatchException;
import com.example.emergencylink.business.services.Service;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.Civilian;
import com.example.emergencylink.objects.Dispatcher;
import com.example.emergencylink.objects.FirstResponder;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.User;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class UserServiceTest {

    /**
     * Test if a proper user can be added to persistence reliably
     */
    @Test
    public void addGoodUserTest(){
        Service<User> userService = initService();

        User user = new Civilian(101, "Sam", "Picker");

        //empty list
        assertEquals(0, userService.getAll().size());

        userService.add(user);

        //add 1 user
        assertEquals(1, userService.getAll().size());
    }

    /**
     * Test if proper users can be added to persistence reliably
     */
    @Test
    public void addMultiGoodUserTest(){
        Service<User> userService = initService();

        User user1 = new Civilian(101, "Sam", "Picker");
        User user2 = new Civilian(102, "Jessica", "Harrington");
        User user3 = new Civilian(103, "Oblong", "Head");

        //empty list
        assertEquals(0, userService.getAll().size());

        userService.add(user1);
        userService.add(user2);
        userService.add(user3);

        //add multiple user
        assertEquals(3, userService.getAll().size());

    }

    /**
     * Test if duplicate userIds are not added to persistence
     */
    @Test(expected = IdAlreadyExists.class)
    public void addUserSameId(){
        Service<User> userService = initService();

        User user1 = new Civilian(101, "test", "test");
        User user2 = new Civilian(101, "test", "test"); //same ID as user1

        //empty list
        assertEquals(0, userService.getAll().size());

        userService.add(user1);
        userService.add(user2);   //adding user with the same ID
    }

    /**
     * Test for adding a null user
     */
    @Test(expected = IllegalArgumentException.class)
    public void nullUserTest(){
        Service<User> userService = initService();

        //adding null user
        userService.add(null);
    }

    /**
     * Test for adding user with invalid id
     */
    @Test(expected = InvalidIdException.class)
    public void invalidIdTest(){
        Service<User> userService = initService();

        User civ = new Civilian(-1, "test", "test");

        //adding invalid ID
        userService.add(civ);
    }

    /**
     * Test for adding a user with invalid first name [""]
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidFNameEmptyTest(){
        Service<User> userService = initService();

        User civ = new Civilian(1, "", "test");

        //adding invalid first name
        userService.add(civ);
    }

    /**
     * Test for adding a user with invalid first name ["space"]
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidFNameSpaceTest(){
        Service<User> userService = initService();

        User civ = new Civilian(1, " ", "test");

        //adding invalid first name
        userService.add(civ);
    }

    /**
     * Test for adding a user with invalid first name [null]
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidFNameNullTest(){
        Service<User> userService = initService();

        User civ = new Civilian(1, null, "test");

        //adding invalid first name
        userService.add(civ);
    }

    /**
     * Test for adding a user with invalid last name [""]
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidLNameEmptyTest(){
        Service<User> userService = initService();

        User civ = new Civilian(1, "test", "");

        //adding invalid last name
        userService.add(civ);
    }

    /**
     * Test for adding a user with invalid last name ["space"]
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidLNameSpaceTest(){
        Service<User> userService = initService();

        User civ = new Civilian(1, "test", " ");

        //adding invalid last name
        userService.add(civ);
    }

    /**
     * Test for adding a user with invalid last name [null]
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidLNameNullTest(){
        Service<User> userService = initService();

        User civ = new Civilian(1, "test", null);

        //adding invalid last name
        userService.add(civ);
    }

    /**
     * Test for adding a user with invalid user type
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidUserTypeTest(){
        Service<User> userService = initService();

        User civ = new Civilian(1, "test", "test");

        //set user type to null
        civ.setUserType(null);

        //adding invalid user type
        userService.add(civ);
    }

    /**
     * Test for adding first responder with invalid type
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidFRTypeTest(){
        Service<User> userService = initService();

        //type is never initialized
        User firstResponder = new FirstResponder(1, "test", "test");

        //adding invalid first responder type
        userService.add(firstResponder);
    }

    /**
     * Test for adding first responder with invalid status
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidFRStatusTest(){
        Service<User> userService = initService();

        FirstResponder firstResponder = new FirstResponder(1, "test", "test");

        //set first responder status to null
        firstResponder.setStatus(null);

        //adding invalid first responder status
        userService.add(firstResponder);
    }

    /**
     * Test if a proper user can be added to persistence reliably
     */
    @Test
    public void getGoodUserTest(){
        Service<User> userService = initService();

        User user = new Civilian(101, "Sam", "Picker");

        userService.add(user);

        //check that a user is retrieved
        assertNotNull(userService.getById(user.getId()));
    }

    /**
     * Test if a bad user ID throws errors as expected
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidGetUserIdTest(){
        Service<User> userService = initService();

        //search invalid ID
        userService.getById(-1);
    }

    /**
     * Test if a user that does not exist can be returned
     */
    @Test
    public void invalidGetUserNullTest(){
        Service<User> userService = initService();

        User user1 = new Civilian(101, "Sam", "Picker");
        User user2 = new Civilian(102, "Jessica", "Harrington");
        User user3 = new Civilian(103, "Oblong", "Head");

        userService.add(user1);
        userService.add(user2);
        userService.add(user3);

        //search ID that does not exist
        assertNull(userService.getById(100));
    }

    /**
     * Test for invalid dispatcher status
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidDispatcherStatusTest(){
        Service<User> userService = initService();

        Dispatcher user1 = new Dispatcher(1000, "Sam", "Picker");
        user1.setStatus(null);

        userService.add(user1);
    }

    /**
     * Test for good user attribute update
     */
    @Test
    public void goodUpdateUserTest(){
        Service<User> userService =  initService();
        String expected = "expected";

        User user = new Civilian(1001, "Sam", "Picker");

        userService.add(user);

        //change first name
        user.setFName(expected);

        //update persistence
        ((UserService) userService).update(user);

        String result = userService.getById(user.getId()).getFName();

        assertEquals(expected, result);
    }

    /**
     * Test for update of user that does not exist in persistence
     */
    @Test(expected = InvalidIdException.class)
    public void invalidUserUpdateTest(){
        Service<User> userService =  initService();

        //user doesnt exist in persistence
        User user = new Civilian(10086, "Sam", "Picker");


        //update persistence
        ((UserService) userService).update(user);
    }

    /**
     * Test for update of user with bad attribute.
     * <p>same validation as adding users
     */
    @Test(expected = IllegalArgumentException.class)
    public void badUserUpdateTest(){
        Service<User> userService =  initService();

        User user = new Civilian(1001, "Sam", "Picker");

        userService.add(user);

        //illegal user first name
        user.setFName("");

        //update persistence
        ((UserService) userService).update(user);
    }

    //=========================================================//
    //============Availability update tests================//
    //=========================================================//


    /**
     * Test for successful update of first responder availability
     */
    @Test
    public void goodUpdateAvailabilityTest(){
        Service<User> userService = initService();

        FirstResponder responder = new FirstResponder(
                1, "test", "test", IncidentType.EMT
        );

        userService.add(responder);

        //change availability
        CallStatus expected = CallStatus.Available;

        //update persistence
        ((UserService) userService).updateFirstResponderAvailability(responder, expected);

        //check updated availability
        FirstResponder result = (FirstResponder) userService.getById(1);

        assertEquals(expected, result.getStatus());
    }

    /**
     * Test for update of availability for user that does not exist
     */
    @Test(expected = InvalidIdException.class)
    public void invalidUpdateAvailabilityTest(){
        Service<User> userService = initService();

        FirstResponder responder = new FirstResponder(
                1, "test", "test", IncidentType.EMT
        );

        //update availability for user not in persistence
        ((UserService) userService).updateFirstResponderAvailability(
                responder, CallStatus.Available
        );
    }

    /**
     * Test for updating availability with a null user
     */
    @Test(expected = IllegalArgumentException.class)
    public void nullUpdateAvailabilityTest(){
        Service<User> userService = initService();

        //update availability for null user
        ((UserService) userService).updateFirstResponderAvailability(
                null, CallStatus.Available
        );
    }

    /**
     * Test for updating availability of a civilian
     */
    @Test(expected = UserTypeMismatchException.class)
    public void civilianUpdateAvailabilityTest(){
        Service<User> userService = initService();

        User civilian = new Civilian(1, "test", "test");

        userService.add(civilian);

        //attempt to update civilian availability
        ((UserService) userService).updateFirstResponderAvailability(
                civilian, CallStatus.Available
        );
    }


    /**Helper method that instantiates a UserService class
     * @return instance of UserServices
     */
    private Service<User> initService(){
        return new UserService();
    }
}
