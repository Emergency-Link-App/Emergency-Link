package com.example.emergencylink.business.services;

import static org.junit.Assert.assertEquals;

import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.business.util.FakeHasher;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.persistence.fake.StubCredentialRepository;
import com.example.emergencylink.persistence.fake.StubIncidentRepository;
import com.example.emergencylink.persistence.fake.StubUserRepository;
import com.example.emergencylink.testutil.TestUser;


import org.junit.Before;
import org.junit.Test;


public class DispatchServiceTest {
    private UserService userService;
    private IncidentService incidentService;
    private DispatchService dispatch;
    @Before
    public void setup(){
        this.userService = new UserService(new StubUserRepository(), new FakeHasher(), new StubCredentialRepository());
        this.incidentService = new IncidentService(new StubIncidentRepository());
        this.dispatch = new DispatchService(incidentService, userService);
    }


    //Test updating first responders
    @Test()
    public void testAddingFirstResponderUpdatesStatus(){
        Incident existing = incidentService.getById(1);
        existing.addAssignedResponder(userService.getById(1).getId());
        dispatch.updateIncident(existing);
        User user = userService.getById(1);
        assertEquals(CallStatus.Responding,user.getCallStatus());
    }

    //Test updating first responders
    @Test()
    public void testRemovingFirstResponderUpdatesStatus(){
        Incident existing = incidentService.getById(2);
        existing.removeAssignedResponder(userService.getById(3).getId());
        dispatch.updateIncident(existing);
        User user = userService.getById(1);


        assertEquals(CallStatus.Available,user.getCallStatus());
    }
    @Test(expected = IllegalArgumentException.class)
    public void testUpdateWithNullIncidentThrowsException(){
        dispatch.updateIncident(null);
    }

    @Test(expected = InvalidIdException.class)
    public void testUpdateWithNewIncidentThrowsException(){
        Incident newIncident = new Incident();
        dispatch.updateIncident(newIncident);
    }

    @Test
    public void testCreatingIncidentFunctions(){
        Incident incident = new Incident("Title", "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);
        User user = userService.add(TestUser.aFirstResponder().build());

        incident.addAssignedResponder(user.getId());
        dispatch.dispatchIncident(incident);
    }

    @Test
    public void testCreatingIncidentUpdatesFirstResponderStatus(){
        Incident incident = new Incident("Title", "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);
        User user = userService.add(TestUser.aFirstResponder().build());
        int newId = user.getId();
        incident.addAssignedResponder(newId);
        dispatch.dispatchIncident(incident);

        User userCheck = userService.getById(newId);
        assertEquals(CallStatus.Responding, userCheck.getCallStatus());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateWithNullIncidentThrowsException(){
        IncidentService incidentService = new IncidentService(new StubIncidentRepository());
        DispatchService dispatch = new DispatchService(incidentService, userService);
        dispatch.dispatchIncident(null);
    }
}
