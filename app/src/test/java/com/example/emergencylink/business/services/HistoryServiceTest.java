package com.example.emergencylink.business.services;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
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
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

public class HistoryServiceTest {
    private HistoryService service;
    private HistoryRepo repo;
    private Clock clock;
    private SessionToken token;
    private static final Instant NOW = Instant.parse("2026-11-14T15:00:00Z");

    /**
     * This will run before every test and reset the above service and repos.
     */
    @Before
    public void setup(){
        this.repo = new StubHistoryRepo();
        this.service =new HistoryService(repo);
        this.token = new SessionToken(1,"test","fn","ln", UserType.Dispatcher);
        clock = mock(Clock.class);
        when(clock.instant()).thenReturn(NOW);
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);
    }

    /**
     * This is used to capture the item that is saved by the HistoryService into
     *  the hsitory repo.
     *
     */
    private HistoryItem captureSaved(){
        ArgumentCaptor<HistoryItem> captor = ArgumentCaptor.forClass(HistoryItem.class);
        verify(repo, times(1)).add(captor.capture());
        verifyNoMoreInteractions(repo);
        return captor.getValue();
    }


    @Test
    public void historyWritesCorrectly(){
        Clock clock = mock(Clock.class);
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        when(clock.instant()).thenReturn(now);
        Incident newIncident = new Incident(1,"T","D","L", IncidentStatus.IN_PROGRESS,
                IncidentType.EMT, IncidentPriority.LOW);
        newIncident.setCreated(clock.instant());
        newIncident.setUpdated(clock.instant());
        SessionToken test = new SessionToken(1,"Heisenberg","Walter",
                "White", UserType.Dispatcher);

        test.setCreated(clock.instant());
        service.recordCreate(test,token);

        HistoryItem saved = captureSaved();
        assertEquals(ActionType.CREATE, saved.getType());
        assertEquals(1, saved.getUserId());
        assertEquals(5, saved.getIncidentId());
        assertEquals(NOW, saved.getDateTime());
        assertEquals("Created incident 5", saved.getDescription());
    }
}
