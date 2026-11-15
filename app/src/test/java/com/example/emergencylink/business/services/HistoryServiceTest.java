package com.example.emergencylink.business.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.emergencylink.objects.ActionType;
import com.example.emergencylink.objects.HistoryItem;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.persistence.fake.StubHistoryRepo;
import com.example.emergencylink.persistence.interfaces.HistoryRepo;

import org.junit.Before;
import org.junit.Test;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;

public class HistoryServiceTest {
    HistoryService service;
    HistoryRepo repo;

    @Before
    public void setup(){
        repo = new StubHistoryRepo();
        service = new HistoryService(repo);
    }

    @Test
    public void historyWritesCorrectly(){
        Clock clock = mock(Clock.class);
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        when(clock.instant()).thenReturn(now);
        Incident newIncident = new Incident(1,"T","D","L", IncidentStatus.IN_PROGRESS,
                IncidentType.EMT, IncidentPriority.LOW);
        newIncident.setCreated(clock.instant());
        newIncident.setUpdate(clock.instant());
        SessionToken test = new SessionToken(1,"Heisenberg","Walter",
                "White", UserType.Dispatcher);

        service.recordCreate(newIncident,test);

        ArrayList<HistoryItem> items = repo.getAllByIncidentId(1);
        HistoryItem item = items.getFirst();
        assertEquals(1,items.size());
        assertEquals(now,item.getDateTime());
        assertEquals("Created Incident 1", item.getDescription());
        assertEquals(1, item.getUserId());
        assertEquals(1, item.getUserId());
    }
}
