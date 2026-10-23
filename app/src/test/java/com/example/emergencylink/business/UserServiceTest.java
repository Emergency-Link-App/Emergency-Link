package com.example.emergencylink.business;

import com.example.emergencylink.Exceptions.IdAlreadyExists;
import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.persistence.fake.StubUserRepository;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.FirstResponder;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.User;

import static org.junit.Assert.assertNotEquals;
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
        assertNotNull(userService.add(new FirstResponder(0, "Sam", "Picker", IncidentType.EMT)));
    }

    /**
     * Test if proper users can be added to persistence reliably
     */
    @Test
    public void addMultiGoodUserTest(){
        UserService userService =  initService();
        int numAdded = 3;
        int expected = userService.getAll().size() + numAdded;

        userService.add(new FirstResponder(0, "Sam", "Picker", IncidentType.FIRE));
        userService.add(new FirstResponder(0, "Jessica", "Harrington", IncidentType.FIRE));
        userService.add(new FirstResponder(0, "Oblong", "Head", IncidentType.FIRE));

        //add multiple user
        int actual = userService.getAll().size();
        assertEquals(expected, actual);

    }

    /**
     * Test if duplicate userIds are not added to persistence
     */
    @Test
    public void newUserGetsUniqueId(){
        UserService userService =  initService();

        User user = userService.add(new FirstResponder(0, "Oblong", "Head",IncidentType.FIRE));

        //add user ID that already exist
        User user2 = userService.add(new FirstResponder(0, "test", "test",IncidentType.FIRE));

        assertNotEquals(user.getId(), user2.getId());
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

        User civ = new FirstResponder(-1, "test", "test", IncidentType.FIRE);

        //adding invalid ID
        userService.add(civ);
    }

    /**
     * Test for adding a user with invalid first name [""]
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidFNameEmptyTest(){
        UserService userService =  initService();

        User civ = new FirstResponder(0, "", "test", IncidentType.FIRE);

        //adding invalid first name
        userService.add(civ);
    }

    /**
     * Test for adding a user with invalid first name ["space"]
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidFNameSpaceTest(){
        UserService userService =  initService();

        User civ = new FirstResponder(0, " ", "test", IncidentType.FIRE);

        //adding invalid first name
        userService.add(civ);
    }

    /**
     * Test for adding a user with invalid first name [null]
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidFNameNullTest(){
        UserService userService =  initService();

        User civ = new FirstResponder(0, null, "test", IncidentType.FIRE);

        //adding invalid first name
        userService.add(civ);
    }

    /**
     * Test for adding a user with invalid last name [""]
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidLNameEmptyTest(){
        UserService userService =  initService();

        User civ = new FirstResponder(0, "test", "", IncidentType.FIRE);

        //adding invalid last name
        userService.add(civ);
    }

    /**
     * Test for adding a user with invalid last name ["space"]
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidLNameSpaceTest(){
        UserService userService =  initService();

        User civ = new FirstResponder(0, "test", " ", IncidentType.FIRE);

        //adding invalid last name
        userService.add(civ);
    }

    /**
     * Test for adding a user with invalid last name [null]
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidLNameNullTest(){
        UserService userService =  initService();

        User civ = new FirstResponder(0, "test", null, IncidentType.FIRE);

        //adding invalid last name
        userService.add(civ);
    }

    /**
     * Test for adding a user with invalid user type
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidUserTypeTest(){
        UserService userService =  initService();

        User civ = new FirstResponder(0, "test", "test", IncidentType.FIRE);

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
        User firstResponder = new FirstResponder(0, "test", "test",null);

        //adding invalid first responder type
        userService.add(firstResponder);
    }

    /**
     * Test for adding first responder with invalid status
     */
    @Test(expected = IllegalArgumentException.class)
    public void invalidFRStatusTest(){
        UserService userService =  initService();

        FirstResponder firstResponder = new FirstResponder(0, "test", "test",IncidentType.FIRE);

        //set first responder status to null
        firstResponder.setStatus(null);

        //adding invalid first responder status
        userService.add(firstResponder);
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




    //=========================================================//
    //============Availability update tests====================//
    //=========================================================//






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
