package com.example.emergencylink.business;

import com.example.emergencylink.Exceptions.IdAlreadyExists;
import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.Exceptions.UserTypeMismatchException;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.persistence.fake.StubUserRepository;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.Civilian;
import com.example.emergencylink.objects.Dispatcher;
import com.example.emergencylink.objects.FirstResponder;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.User;

import static org.junit.Assert.assertTrue;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.util.List;

public class UserServiceTest {

    /**
     * Test if a proper user can be added to persistence reliably
     */
    @Test
    public void addGoodUserTest(){
        UserService userService =  initService();

        //add 1 user
        assertNotNull(userService.add(new Civilian(101, "Sam", "Picker")));
    }

    /**
     * Test if proper users can be added to persistence reliably
     */
    @Test
    public void addMultiGoodUserTest(){
        UserService userService =  initService();
        int numAdded = 0;

        try {
            if(userService.add(new Civilian(102, "Sam", "Picker")) != null) numAdded++;
            if(userService.add(new Civilian(103, "Jessica", "Harrington")) != null) numAdded++;
            if(userService.add(new Civilian(104, "Oblong", "Head")) != null) numAdded++;
        }finally {
            //add multiple user
            assertEquals(3, numAdded);
        }
    }

    /**
     * Test if duplicate userIds are not added to persistence
     */
    @Test(expected = IdAlreadyExists.class)
    public void addUserSameId(){
        UserService userService =  initService();

        userService.add(new Civilian(105, "Oblong", "Head"));

        //add user ID that already exist
        userService.add(new Civilian(105, "test", "test"));
    }

    /**
     * Test for adding a null user
     */
    @Test(expected = IllegalArgumentException.class)
    public void nullUserTest(){
        UserService userService =  initService();

        //adding null user
        userService.add(null);
    }

    /**
     * Test for adding user with invalid id
     */
    @Test(expected = InvalidIdException.class)
    public void invalidIdTest(){
        UserService userService =  initService();

        User civ = new Civilian(-1, "test", "test");

        //adding invalid ID
        userService.add(civ);
    }

    /**
     * Test for adding a user with invalid first name [""]
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidFNameEmptyTest(){
        UserService userService =  initService();

        User civ = new Civilian(1, "", "test");

        //adding invalid first name
        userService.add(civ);
    }

    /**
     * Test for adding a user with invalid first name ["space"]
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidFNameSpaceTest(){
        UserService userService =  initService();

        User civ = new Civilian(1, " ", "test");

        //adding invalid first name
        userService.add(civ);
    }

    /**
     * Test for adding a user with invalid first name [null]
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidFNameNullTest(){
        UserService userService =  initService();

        User civ = new Civilian(1, null, "test");

        //adding invalid first name
        userService.add(civ);
    }

    /**
     * Test for adding a user with invalid last name [""]
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidLNameEmptyTest(){
        UserService userService =  initService();

        User civ = new Civilian(1, "test", "");

        //adding invalid last name
        userService.add(civ);
    }

    /**
     * Test for adding a user with invalid last name ["space"]
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidLNameSpaceTest(){
        UserService userService =  initService();

        User civ = new Civilian(1, "test", " ");

        //adding invalid last name
        userService.add(civ);
    }

    /**
     * Test for adding a user with invalid last name [null]
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidLNameNullTest(){
        UserService userService =  initService();

        User civ = new Civilian(1, "test", null);

        //adding invalid last name
        userService.add(civ);
    }

    /**
     * Test for adding a user with invalid user type
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidUserTypeTest(){
        UserService userService =  initService();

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
        UserService userService =  initService();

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
        UserService userService =  initService();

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
        UserService userService =  initService();

        User user = new Civilian(106, "Sam", "Picker");

        userService.add(user);

        //check that a user is retrieved
        assertNotNull(userService.getById(user.getId()));
    }

    /**
     * Test if a bad user ID throws errors as expected
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidGetUserIdTest(){
        UserService userService =  initService();

        //search invalid ID
        userService.getById(-1);
    }

    /**
     * Test if a user that does not exist can be returned
     */
    @Test
    public void invalidGetUserNullTest(){
        UserService userService =  initService();

        //search ID that does not exist
        //list has userID [101, 102, 103, 104, 105, 106]
        assertNull(userService.getById(100000));
    }

    /**
     * Test for invalid dispatcher status
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidDispatcherStatusTest(){
        UserService userService =  initService();

        Dispatcher user1 = new Dispatcher(1000, "Sam", "Picker");
        user1.setStatus(null);

        userService.add(user1);
    }

    /**
     * Test for good user attribute update
     */
    @Test
    public void goodUpdateUserTest(){
        UserService userService =   initService();
        String expected = "expected";

        User user = new Civilian(1001, "Sam", "Picker");

        userService.add(user);

        //change first name
        user.setFName(expected);

        //update persistence
        userService.update(user);

        String result = userService.getById(user.getId()).getFName();

        assertEquals(expected, result);
    }

    /**
     * Test for update of user that does not exist in persistence
     */
    @Test(expected = InvalidIdException.class)
    public void invalidUserUpdateTest(){
        UserService userService = initService();

        //user doesn't exist in persistence
        User user = new Civilian(10086, "Sam", "Picker");


        //update persistence
        (userService).update(user);
    }

    /**
     * Test for update of user with bad attribute.
     * <p>same validation as adding users
     */
    @Test(expected = IllegalArgumentException.class)
    public void badUserUpdateTest(){
        UserService userService = initService();

        User user = new Civilian(1002, "Sam", "Picker");

        userService.add(user);

        //illegal user first name
        user.setFName("");

        //update persistence
        userService.update(user);
    }

    //=========================================================//
    //============Availability update tests====================//
    //=========================================================//

    /**
     * Test for successful update of first responder availability
     */
    @Test
    public void goodUpdateAvailabilityTest() {
        UserService userService = initService();

        FirstResponder responder = new FirstResponder(
                1, "test", "test", IncidentType.EMT
        );

        userService.add(responder);

        // Change availability
        CallStatus expected = CallStatus.Available;

        // Update persistence
        userService.updateFirstResponderAvailability(responder, expected);

        // Check updated availability
        FirstResponder result = (FirstResponder) userService.getById(1);

        assertEquals(expected, result.getStatus());
    }

    /**
     * Test for update of availability for user that does not exist
     */
    @Test(expected = InvalidIdException.class)
    public void invalidUpdateAvailabilityTest() {
        UserService userService = initService();

        FirstResponder responder = new FirstResponder(
                1, "test", "test", IncidentType.EMT
        );

        // Update availability for user not in persistence
        userService.updateFirstResponderAvailability(
                responder, CallStatus.Available
        );
    }

    /**
     * Test for updating availability with a null user
     */
    @Test(expected = IllegalArgumentException.class)
    public void nullUpdateAvailabilityTest() {
        UserService userService = initService();

        // Update availability for null user
        userService.updateFirstResponderAvailability(
                null, CallStatus.Available
        );
    }

    /**
     * Test for updating availability of a civilian
     */
    @Test(expected = UserTypeMismatchException.class)
    public void civilianUpdateAvailabilityTest() {
        UserService userService = initService();

        User civilian = new Civilian(1, "test", "test");

        userService.add(civilian);

        // Attempt to update civilian availability
        userService.updateFirstResponderAvailability(
                civilian, CallStatus.Available
        );
    }
    /**
     * Test for delete of user.
     */
    @Test
    public void goodUserDeleteTest(){
        UserService userService =  initService();

        User user = new Civilian(1003, "Sam", "Picker");

        userService.add(user);

        int expectedSize = userService.getAll().size() - 1;

        //delete persistence
        userService.delete(user.getId());

        assertEquals(expectedSize, userService.getAll().size());
    }

    /**
     * Test for deleting user with bad ID.
     */
    @Test(expected = IllegalArgumentException.class)
    public void badUserDeleteTest(){
        UserService userService =  initService();

        //delete persistence
        userService.delete(-1);
    }

    @Test
    public void get_available_responder_returns_user(){
        //arrange
        boolean expected = true;
        boolean result = false;
        UserService userService = initService();
        userService.add(new FirstResponder(0,"Tim","Allen", IncidentType.FIRE));
        List<User> list = userService.getAvailableResponders(IncidentType.FIRE);

        for(User user : list) {
            assertTrue("Not a first responder: " + user.getId(), user instanceof FirstResponder);
            FirstResponder firstResponder = (FirstResponder) user;
            assertEquals("Not a fireFighter:" + firstResponder.getId(), IncidentType.FIRE, firstResponder.getType());
            assertEquals("Not available:" + firstResponder.getId(), CallStatus.Available, firstResponder.getStatus());
        }
    }

    /**Helper method that instantiates a UserService class
     * @return instance of UserServices
     */
    private UserService initService(){
        return new UserService(new StubUserRepository());
    }
}
