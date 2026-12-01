package com.example.emergencylink.business.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.business.util.IncidentObserver;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.persistence.interfaces.IncidentRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

public class IncidentServiceObserverTest {

    private IncidentRepository repo;
    private IncidentService service;
    private Recorder recorder;

    @Before
    public void setUp() {
        repo = mock(IncidentRepository.class);
        Clock clock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
        service = new IncidentService(repo, clock);
        recorder = new Recorder();
        service.addObserver(recorder);
    }

    // ---------- add ----------

    @Test
    public void addNotifiesObserversAfterASuccessfulSave() {
        when(repo.add(any(Incident.class))).thenAnswer(inv -> {
            Incident saved = new Incident((Incident) inv.getArgument(0));
            saved.setId(1);
            return saved;
        });

        Incident saved = service.add(newIncident());

        assertEquals(1, recorder.added.size());
        assertEquals(1, recorder.added.get(0).getId());
        // The observer gets a copy, not the stored object.
        assertNotSame(saved, recorder.added.get(0));
    }

    @Test
    public void addDoesNotNotifyWhenTheRepositoryCannotSave() {
        when(repo.add(any(Incident.class))).thenReturn(null);

        service.add(newIncident());

        assertTrue(recorder.added.isEmpty());
    }

    @Test
    public void addDoesNotNotifyWhenValidationFails() {
        Incident invalid = newIncident();
        invalid.setTitle("");   // an empty title should be rejected by the validator

        assertThrows(InvalidIncidentException.class, () -> service.add(invalid));

        assertTrue(recorder.added.isEmpty());
    }

    // ---------- update ----------

    @Test
    public void updateNotifiesObserversAfterASuccessfulSave() {
        Incident stored = storedIncident(1);
        when(repo.getById(1)).thenReturn(stored);
        when(repo.update(any(Incident.class))).thenAnswer(inv -> inv.getArgument(0));

        Incident saved = service.update(storedIncident(1));

        assertEquals(1, recorder.updated.size());
        assertEquals(1, recorder.updated.get(0).getId());
        assertNotSame(saved, recorder.updated.get(0));
    }

    @Test
    public void updateDoesNotNotifyWhenTheRepositoryCannotSave() {
        when(repo.getById(1)).thenReturn(storedIncident(1));
        when(repo.update(any(Incident.class))).thenReturn(null);

        service.update(storedIncident(1));

        assertTrue(recorder.updated.isEmpty());
    }

    @Test
    public void updateDoesNotNotifyWhenTheIncidentDoesNotExist() {
        when(repo.getById(anyInt())).thenReturn(null);

        assertThrows(RuntimeException.class, () -> service.update(storedIncident(1)));

        assertTrue(recorder.updated.isEmpty());
    }

    // ---------- delete ----------

    @Test
    public void deleteNotifiesObserversWithTheId() {
        when(repo.getById(1)).thenReturn(storedIncident(1));
        when(repo.delete(1)).thenReturn(true);

        service.delete(1);

        assertEquals(List.of(1), recorder.deleted);
    }

    @Test
    public void deleteDoesNotNotifyWhenTheRepositoryCannotDelete() {
        when(repo.getById(1)).thenReturn(storedIncident(1));
        when(repo.delete(1)).thenReturn(false);

        service.delete(1);

        assertTrue(recorder.deleted.isEmpty());
    }

    @Test
    public void deleteDoesNotNotifyForAResolvedIncident() {
        Incident resolved = storedIncident(1);
        resolved.setStatus(IncidentStatus.RESOLVED);
        when(repo.getById(1)).thenReturn(resolved);

        assertThrows(IllegalStateException.class, () -> service.delete(1));

        assertTrue(recorder.deleted.isEmpty());
    }

    // ---------- registering ----------

    @Test
    public void aRemovedObserverIsNotNotified() {
        service.removeObserver(recorder);
        when(repo.getById(1)).thenReturn(storedIncident(1));
        when(repo.delete(1)).thenReturn(true);

        service.delete(1);

        assertTrue(recorder.deleted.isEmpty());
    }

    @Test
    public void addingTheSameObserverTwiceNotifiesItOnce() {
        service.addObserver(recorder);   // already added in setUp
        when(repo.getById(1)).thenReturn(storedIncident(1));
        when(repo.delete(1)).thenReturn(true);

        service.delete(1);

        assertEquals(1, recorder.deleted.size());
    }

    @Test
    public void addingANullObserverIsIgnored() {
        service.addObserver(null);
        when(repo.getById(1)).thenReturn(storedIncident(1));
        when(repo.delete(1)).thenReturn(true);

        service.delete(1);   // would throw a NullPointerException if null had been stored

        assertEquals(1, recorder.deleted.size());
    }

    // ---------- helpers ----------

    private static class Recorder implements IncidentObserver {
        final List<Incident> added = new ArrayList<>();
        final List<Incident> updated = new ArrayList<>();
        final List<Integer> deleted = new ArrayList<>();

        @Override public void onIncidentAdded(Incident incident) { added.add(incident); }
        @Override public void onIncidentUpdated(Incident incident) { updated.add(incident); }
        @Override public void onIncidentDeleted(int incidentId) { deleted.add(incidentId); }
    }

    /** A valid incident that has not been saved yet. */
    private static Incident newIncident() {
        return new Incident("Title", "Description", "Location", openStatus(),
                IncidentType.values()[0], IncidentPriority.HIGH);
    }

    /** A valid incident that already has an id, like one loaded from the repository. */
    private static Incident storedIncident(int id) {
        Incident incident = newIncident();
        incident.setId(id);
        incident.setCreated(Instant.parse("2025-12-31T00:00:00Z"));
        incident.setUpdated(Instant.parse("2025-12-31T00:00:00Z"));
        return incident;
    }

    private static IncidentStatus openStatus() {
        for (IncidentStatus s : IncidentStatus.values()) {
            if (s != IncidentStatus.RESOLVED) return s;
        }
        throw new IllegalStateException("No status other than RESOLVED");
    }
}