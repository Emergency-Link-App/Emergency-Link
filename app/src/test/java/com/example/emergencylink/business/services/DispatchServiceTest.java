package com.example.emergencylink.business.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.business.util.FakeHasher;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.persistence.fake.StubHistoryRepo;
import com.example.emergencylink.persistence.fake.StubCredentialRepository;
import com.example.emergencylink.persistence.fake.StubIncidentRepository;
import com.example.emergencylink.persistence.fake.StubUserRepository;
import com.example.emergencylink.testutil.TestUser;
import org.junit.Before;
import org.junit.Test;

import java.time.Clock;
import java.time.Instant;
public class DispatchServiceTest {
    private DispatchService dispatchService;
    private IncidentService incidentService;
    private UserService userService;
    private SessionToken sessionToken;


    @Before
    public void setUp(){
        Clock clock = mock(Clock.class);
        when(clock.instant()).thenReturn(Instant.parse("2026-01-01T00:00:00Z"));
        this.userService = new UserService(new StubUserRepository(), new FakeHasher(), new StubCredentialRepository());
        this.incidentService = new IncidentService(new StubIncidentRepository(),clock);
        this.dispatchService = new DispatchService(incidentService, userService,
                new HistoryService(new StubHistoryRepo()));
        sessionToken = new SessionToken(1,"TimAllen","Allen","Tim", UserType.Dispatcher);
    }

    //Test updating first responders
    @Test()
    public void testAddingFirstResponderUpdatesStatus(){

        Incident existing = incidentService.getById(1);
        existing.addAssignedResponder(userService.getById(1).getId());
        dispatchService.updateIncident(existing);
        User user = userService.getById(1);
        assertEquals(CallStatus.Responding,user.getCallStatus());
    }

    //Test updating first responders
    @Test()
    public void testRemovingFirstResponderUpdatesStatus(){
        Incident existing = incidentService.getById(2);
        existing.removeAssignedResponder(userService.getById(3).getId());
        dispatchService.updateIncident(existing);
        User user = userService.getById(1);


        assertEquals(CallStatus.Available,user.getCallStatus());
    }
    @Test(expected = IllegalArgumentException.class)
    public void testUpdateWithNullIncidentThrowsException(){
        dispatchService.updateIncident(null);
    }

    @Test(expected = InvalidIdException.class)
    public void testUpdateWithNewIncidentThrowsException(){
        Incident newIncident = new Incident();
        dispatchService.updateIncident(newIncident);
    }

    @Test
    public void testCreatingIncidentFunctions(){
        Incident incident = new Incident("Title", "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);
        User user = userService.add(TestUser.aFirstResponder().build());

        incident.addAssignedResponder(user.getId());
        dispatch.createIncident(incident);
    }

    @Test
    public void testCreatingIncidentUpdatesFirstResponderStatus(){
        Incident incident = new Incident("Title", "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);
        User user = userService.add(TestUser.aFirstResponder().build());
        int newId = user.getId();
        incident.addAssignedResponder(newId);
        dispatch.createIncident(incident);

        User userCheck = userService.getById(newId);
        assertEquals(CallStatus.Responding, userCheck.getCallStatus());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateWithNullIncidentThrowsException(){
        IncidentService incidentService = new IncidentService(new StubIncidentRepository());
        DispatchService dispatch = new DispatchService(incidentService, userService);
        dispatch.createIncident(null);
    }
}
