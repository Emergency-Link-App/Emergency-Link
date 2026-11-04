package com.example.emergencylink.business.services;

import static org.junit.Assert.assertEquals;

import android.telecom.Call;

import com.example.emergencylink.Exceptions.IncidentDoesNotExistException;
import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.FirstResponder;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.persistence.fake.StubIncidentRepository;
import com.example.emergencylink.persistence.fake.StubUserRepository;


import org.junit.Test;

import java.util.List;

public class DispatchServiceTest {


    //Test updating first responders
    @Test()
    public void testAddingFirstResponderUpdatesStatus(){
        UserService userService = new UserService(new StubUserRepository());
        IncidentService incidentService = new IncidentService(new StubIncidentRepository());
        DispatchService dispatch = new DispatchService(incidentService, userService);
        Incident existing = incidentService.getById(1);
        existing.addAssignedResponder(userService.getById(3).getId());
        dispatch.updateIncident(existing);

        FirstResponder user = (FirstResponder)userService.getById(1);

        assertEquals(CallStatus.Responding,user.getStatus());
    }

    //Test updating first responders
    @Test()
    public void testRemovingFirstResponderUpdatesStatus(){
        UserService userService = new UserService(new StubUserRepository());
        IncidentService incidentService = new IncidentService(new StubIncidentRepository());
        DispatchService dispatch = new DispatchService(incidentService, userService);

        Incident existing = incidentService.getById(2);
        existing.removeAssignedResponder(userService.getById(3).getId());
        dispatch.updateIncident(existing);
        FirstResponder user = (FirstResponder)userService.getById(1);


        assertEquals(CallStatus.Available,user.getStatus());
    }
    @Test(expected = IllegalArgumentException.class)
    public void testUpdateWithNullIncidentThrowsException(){
        DispatchService dispatch = new DispatchService(new IncidentService(new StubIncidentRepository()),
                new UserService(new StubUserRepository()));
        dispatch.updateIncident(null);
    }

    @Test(expected = InvalidIdException.class)
    public void testUpdateWithNewIncidentThrowsException(){
        DispatchService dispatch = new DispatchService(new IncidentService(new StubIncidentRepository()),
                new UserService(new StubUserRepository()));
        Incident newIncident = new Incident();
        dispatch.updateIncident(newIncident);
    }

    @Test
    public void testCreatingIncidentFunctions(){
        UserService userService = new UserService(new StubUserRepository());
        IncidentService incidentService = new IncidentService(new StubIncidentRepository());
        DispatchService dispatch = new DispatchService(incidentService, userService);

        Incident incident = new Incident("Title", "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);
        incident.addAssignedResponder(4);
        dispatch.createIncident(incident);
    }

    @Test
    public void testCreatingIncidentUpdatesFirstResponderStatus(){
        UserService userService = new UserService(new StubUserRepository());
        IncidentService incidentService = new IncidentService(new StubIncidentRepository());
        DispatchService dispatch = new DispatchService(incidentService, userService);

        Incident incident = new Incident("Title", "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);
        incident.addAssignedResponder(4);
        dispatch.createIncident(incident);

        FirstResponder user = (FirstResponder)userService.getById(4);
        assertEquals(CallStatus.Responding, user.getStatus());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateWithNullIncidentThrowsException(){
        UserService userService = new UserService(new StubUserRepository());
        IncidentService incidentService = new IncidentService(new StubIncidentRepository());
        DispatchService dispatch = new DispatchService(incidentService, userService);
        dispatch.createIncident(null);
    }

}
