package com.example.emergencylink.business.services;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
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
import java.util.Arrays;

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
        this.repo = mock(StubHistoryRepo.class);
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
        when(clock.instant()).thenReturn(NOW);
        Incident newIncident = new Incident(1,"T","D","L", IncidentStatus.IN_PROGRESS,
                IncidentType.EMT, IncidentPriority.LOW);
        newIncident.setCreated(clock.instant());
        newIncident.setUpdated(clock.instant());
        SessionToken test = new SessionToken(1,"Heisenberg","Walter",
                "White", UserType.Dispatcher);
        service.recordCreate(newIncident,token);

        HistoryItem saved = captureSaved();
        assertEquals(ActionType.CREATE, saved.getType());
        assertEquals(1, saved.getUserId());
        assertEquals(1, saved.getIncidentId());
        assertEquals(NOW, saved.getDateTime());
        assertEquals("Created incident 1, title: T", saved.getDescription());
    }

    @Test
    public void updateHistoryWorksCorrectly(){
        Incident original = new Incident(1,"t","d","l", IncidentStatus.NEW,
                IncidentType.FIRE, IncidentPriority.LOW);
        original.setCreated(clock.instant());
        original.setUpdated(clock.instant());
        Incident edited = new Incident(1,"Title","Description","Location",
                IncidentStatus.RESOLVED,IncidentType.EMT, IncidentPriority.HIGH);
        edited.setUpdated(clock.instant());
        edited.setCreated(clock.instant());
        service.recordEdit(edited, original, token,
                Arrays.asList("Fire Unit 1", "Fire Unit 2"), Arrays.asList("Police Unit 99"));

        HistoryItem saved = captureSaved();
        assertEquals(ActionType.EDIT, saved.getType());
        assertTrue(saved.getDescription().contains("Description changed: From {d} To {Description}"));
        assertTrue(saved.getDescription().contains("Title changed: From {t} To {Title}"));
        assertTrue(saved.getDescription().contains("Type changed: From {"+original.getType().getDisplayValue()
                +"} To {"+edited.getType().getDisplayValue()+"}"));
        assertTrue(saved.getDescription().contains("Status changed: From {"+original.getStatus().getDisplayValue()
                +"} To {"+edited.getStatus().getDisplayValue()+"}"));
        assertTrue(saved.getDescription().contains("Priority changed: From {"+original.getPriority().getDisplayValue()
                +"} To {"+edited.getPriority().getDisplayValue()+"}"));
        assertTrue(saved.getDescription().contains("Unit assigned: {Fire Unit 1}"));
        assertTrue(saved.getDescription().contains("Unit assigned: {Fire Unit 2}"));
        assertTrue(saved.getDescription().contains("Unit released: {Police Unit 99}"));
    }
    @Test
    public void updateHistoryOmitsUnitLinesWhenNoUnitChange() {
        Incident original = new Incident(1, "t", "d", "l", IncidentStatus.NEW,
                IncidentType.FIRE, IncidentPriority.LOW);
        Incident edited = new Incident(1, "t2", "d", "l", IncidentStatus.NEW,
                IncidentType.FIRE, IncidentPriority.LOW);
        edited.setUpdated(clock.instant());

        service.recordEdit(edited, original, token, null, null);

        HistoryItem saved = captureSaved();
        assertTrue(saved.getDescription().contains("Title changed: From {t} To {t2}"));
        assertFalse(saved.getDescription().contains("Unit"));
    }
}
