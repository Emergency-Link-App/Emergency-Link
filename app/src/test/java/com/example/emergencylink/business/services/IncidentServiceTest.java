package com.example.emergencylink.business.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.times;

import com.example.emergencylink.Exceptions.*;
import com.example.emergencylink.objects.IncidentSortOption;
import com.example.emergencylink.persistence.fake.StubIncidentRepository;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.persistence.interfaces.IncidentRepository;
import com.example.emergencylink.persistence.query.IncidentQuery;


import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;

public class IncidentServiceTest {
    IncidentService service;
    private IncidentRepository mockIncidentRepository;
    private IncidentService mockIncidentService;
    @Before
    public void tearDown(){
        this.service = new IncidentService(new StubIncidentRepository(), Clock.systemUTC());
        mockIncidentRepository = mock(IncidentRepository.class);
        mockIncidentService = new IncidentService(mockIncidentRepository,Clock.systemUTC());
    }
    //=============================
    //ADD tests
    //=============================


    @Test(expected = IllegalArgumentException.class)
    public void addWithExistingId(){
        //Arrange
        //Act
        Incident i = new Incident(1000, "Test","Test","Test", IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW);
        service.add(i);
    }

    @Test(expected = InvalidIncidentException.class)
    public void addWithNullType(){
        //Arrange
        IncidentService service = mockIncidentService;

        //Act
        Incident i = new Incident(0,"Test", "Test","Test",IncidentStatus.NEW, null, IncidentPriority.LOW);

        when(mockIncidentRepository.add(i)).thenReturn(i);

        service.add(i);

        verifyNoInteractions(mockIncidentRepository);
    }

    @Test(expected = InvalidIncidentException.class)
    public void addWithNullTitle(){
        //Arrange
        IncidentService service = mockIncidentService;

        //Act
        Incident i = new Incident(0, null, "Test","Test",IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW);

        when(mockIncidentRepository.add(i)).thenReturn(i);

        service.add(i);

        verifyNoInteractions(mockIncidentRepository);
    }

    @Test(expected = InvalidIncidentException.class)
    public void addWithNullDescription(){
        //Arrange
        IncidentService service = mockIncidentService;
        //Act
        Incident i = new Incident(0, "Test", null,"Test",IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW);

        when(mockIncidentRepository.add(i)).thenReturn(i);

        service.add(i);

        verifyNoInteractions(mockIncidentRepository);
    }

    @Test(expected = InvalidIncidentException.class)
    public void addWithNullLocation(){
        //Arrange
        IncidentService service = mockIncidentService;
        //Act
        Incident i = new Incident(0, "Test","Test",null,IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW);

        when(mockIncidentRepository.add(i)).thenReturn(i);

        service.add(i);

        verifyNoInteractions(mockIncidentRepository);
    }

    @Test(expected = IllegalArgumentException.class)
    public void addWithNullIncident(){
        //Arrange
        IncidentService service = mockIncidentService;

        //Act
        Incident i = null;
        when(mockIncidentRepository.add(i)).thenReturn(i);
        service.add(i);

        verifyNoInteractions(mockIncidentRepository);
    }

    @Test(expected = InvalidIncidentException.class)
    public void addWithEmptyTitle(){
        //Arrange
        IncidentService service = mockIncidentService;

        //Act
        Incident i = new Incident(0, "","Test","Test", IncidentStatus.NEW,IncidentType.EMT, IncidentPriority.LOW);

        when(mockIncidentRepository.add(i)).thenReturn(i);

        service.add(i);

        verifyNoInteractions(mockIncidentRepository);
    }

    @Test(expected = InvalidIncidentException.class)
    public void addWithEmptyLocation(){
        //Arrange
        IncidentService service = mockIncidentService;

        //Act
        Incident i = new Incident(0, "Test","Test","", IncidentStatus.NEW,IncidentType.EMT, IncidentPriority.LOW);

        when(mockIncidentRepository.add(i)).thenReturn(i);

        service.add(i);

        verifyNoInteractions(mockIncidentRepository);
    }

    @Test
    public void addWithPrioritySuccessfully() {
        Incident incident = new Incident(
                0,
                "Test",
                "Test","Test",
                IncidentStatus.NEW,
                IncidentType.EMT,
                IncidentPriority.LOW
        );

        // Act
        Incident added = service.add(incident);

        // Assert
        assertEquals(IncidentPriority.LOW, added.getPriority());
    }

    @Test
    public void copyConstructorPreservesPriority() {
        // Arrange
        Incident original = new Incident(
                0,
                "Test",
                "Test","Test",
                IncidentStatus.NEW,
                IncidentType.EMT,
                IncidentPriority.LOW
        );

        // Act
        Incident copy = new Incident(original);

        // Assert
        assertEquals(original.getPriority(), copy.getPriority());
    }

    @Test(expected = InvalidIncidentException.class)
    public void addWithNullPriority() {
        // Arrange
        IncidentService service = mockIncidentService;

        Incident incident = new Incident(
                0,
                "Test",
                "Test","Test",
                IncidentStatus.NEW,
                IncidentType.EMT,
                null
        );

        when(mockIncidentRepository.add(incident)).thenReturn(incident);

        // Act
        service.add(incident);

        verifyNoInteractions(mockIncidentRepository);
    }

    //=============================
    //GET tests
    //=============================


    @Test(expected = InvalidIdException.class)
    //Fixed this since you are hoping for an exception by ID. Setting type null would throw that exception.
    public void getInvalidIdThrowsException(){
        //Arrange
        IncidentService service = mockIncidentService;

        //Act
        Incident added = new Incident(new Incident(0, "Test","Test","Test",IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW));

        when(mockIncidentRepository.add(added)).thenReturn(added);

        service.add(added);

        Incident result = service.getById(-1);

        //check
        assertEquals(added,result);
    }
    @Test
    public void getIncidentNotFoundReturnsNull(){
        Incident expected = null;
        //Act
        Incident actual = service.getById(10);

        //check
        assertEquals(expected,actual);
    }

    @Test
    public void getAll(){
        int expected = 2 + service.getAll().size();
        //Act
        service.add(new Incident(0, "Test","Test","Test", IncidentStatus.NEW,IncidentType.EMT, IncidentPriority.LOW));
        service.add(new Incident(0, "Test","Test","Test",IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW));

        //check
        int result = service.getAll().size();
        assertEquals(expected,result);
    }



    //=================================
    //Test for updates
    //=================================

    @Test
    public void updateSuccessfully() {
        Incident original = service.add(new Incident(
                0, "Original", "Original description", "Original location",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW
        ));

        Incident updated = new Incident(
                original.getId(),
                "Updated", "Updated description", "New location",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.HIGH
        );

        //act
        service.update(updated);
        Incident result = service.getById(original.getId());

                //assert
        assertEquals("Updated", result.getTitle());
        assertEquals("Updated description", result.getDescription());
        assertEquals("New location", result.getLocation());
        assertEquals(IncidentPriority.HIGH, result.getPriority());
        assertEquals("Updated",
                service.getById(original.getId()).getTitle());
    }

    @Test(expected = IllegalArgumentException.class)
    public void updateNullIncidentThrowsException() {
        //arrange
        IncidentService service = mockIncidentService;

        when(mockIncidentRepository.update(null)).thenReturn(null);

        //act
        service.update(null);
    }

    @Test(expected = InvalidIdException.class)
    public void updateInvalidIdThrowsException() {
        Incident invalid = new Incident(
                0, "Test", "Description", "Location",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW
        );

        //act
        service.update(invalid);
    }

    @Test(expected = IncidentDoesNotExistException.class)
    public void updateNonexistentIncidentThrowsException() {
        Incident missing = new Incident(
                100, "Test", "Description", "Location",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW
        );

        //Act
        service.update(missing);
    }

    @Test(expected = InvalidIncidentException.class)
    public void updateNullTitleThrowsException() {
        Incident original = service.add(new Incident(
                0, "Original", "Description", "Location",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW
        ));

        Incident invalid = new Incident(
                original.getId(),
                null, "Description", "Location",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW
        );

        //Act

        service.update(invalid);
    }

    @Test(expected = InvalidIdException.class)
    public void testDeleteWithInvalidIdThrows() {
        service.delete(0);
    }

    @Test
    public void testDeleteUnknownIncidentNeverCallsRepoDelete() {
        when(mockIncidentRepository.getById(7)).thenReturn(null);
        try {
            mockIncidentService.delete(7);
            throw new AssertionError("Expected IncidentDoesNotExistException");
        } catch (IncidentDoesNotExistException expected) {
            verify(mockIncidentRepository, never()).delete(anyInt());
        }
    }

    @Test
    public void testDeleteResolvedIncidentIsRejectedAndNeverDeleted() {
        Incident resolved = new Incident(3, "Title", "Description", "Location",
                IncidentStatus.RESOLVED, IncidentType.FIRE, IncidentPriority.LOW);
        when(mockIncidentRepository.getById(3)).thenReturn(resolved);
        try {
            mockIncidentService.delete(3);
            throw new AssertionError("Expected IllegalStateException");
        } catch (IllegalStateException expected) {
            verify(mockIncidentRepository, never()).delete(anyInt());
        }
    }

    @Test
    public void testDeleteUnresolvedIncidentCallsRepoOnce() {
        Incident open = new Incident(4, "Title", "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);
        when(mockIncidentRepository.getById(4)).thenReturn(open);

        mockIncidentService.delete(4);

        verify(mockIncidentRepository, times(1)).delete(4);
    }

    //=================================
    //FIND tests (find / findIncidents)
    //=================================

    private Incident sampleIncident(int id, String title) {
        return new Incident(id, title, "Description", "Location",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.LOW);
    }

    @Test
    public void testFindReturnsRepositoryResults() {
        ArrayList<Incident> stored = new ArrayList<>();
        stored.add(sampleIncident(1, "One"));
        stored.add(sampleIncident(2, "Two"));
        when(mockIncidentRepository.find(any(IncidentQuery.class))).thenReturn(stored);

        ArrayList<Incident> result = mockIncidentService.find(
                IncidentType.FIRE, IncidentStatus.NEW, IncidentPriority.LOW,
                IncidentSortOption.PRIORITY_HIGH_FIRST);

        assertEquals(2, result.size());
        assertEquals("One", result.get(0).getTitle());
        assertEquals("Two", result.get(1).getTitle());
        verify(mockIncidentRepository, times(1)).find(any(IncidentQuery.class));
    }

    @Test
    public void testFindReturnsACopyNotTheRepositoryList() {
        ArrayList<Incident> stored = new ArrayList<>();
        stored.add(sampleIncident(1, "One"));
        when(mockIncidentRepository.find(any(IncidentQuery.class))).thenReturn(stored);

        ArrayList<Incident> result = mockIncidentService.find(null, null, null, null);

        assertNotSame(stored, result);
        result.clear();
        assertEquals(1, stored.size()); // changing the result must not touch the repository's list
    }

    @Test
    public void testFindWithNoMatchesReturnsEmptyList() {
        when(mockIncidentRepository.find(any(IncidentQuery.class))).thenReturn(new ArrayList<>());

        ArrayList<Incident> result = mockIncidentService.find(
                IncidentType.EMT, IncidentStatus.RESOLVED, IncidentPriority.HIGH, null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testFindWithNullFiltersAndSortStillQueriesRepository() {
        when(mockIncidentRepository.find(any(IncidentQuery.class))).thenReturn(new ArrayList<>());

        mockIncidentService.find(null, null, null, null);

        ArgumentCaptor<IncidentQuery> captor = ArgumentCaptor.forClass(IncidentQuery.class);
        verify(mockIncidentRepository, times(1)).find(captor.capture());
        assertNotNull(captor.getValue());
    }

    @Test
    public void testFindIncidentsReturnsRepositoryResults() {
        ArrayList<Incident> stored = new ArrayList<>();
        stored.add(sampleIncident(5, "Warehouse fire"));
        when(mockIncidentRepository.find(any(IncidentQuery.class))).thenReturn(stored);

        ArrayList<Integer> responders = new ArrayList<>();
        responders.add(1);
        IncidentQuery query = IncidentQuery.BuilderFactory()
                .withId(5).withTitle("Warehouse fire").withDescription("Description")
                .withLocation("Location").withStatus(IncidentStatus.NEW)
                .withType(IncidentType.FIRE).withPriority(IncidentPriority.LOW)
                .withAssignedResponders(responders)
                .withCreated(Instant.parse("2026-01-15T10:30:00Z"))
                .withUpdated(Instant.parse("2026-01-16T10:30:00Z"))
                .withLimit(10).withSort(IncidentSortOption.PRIORITY_HIGH_FIRST)
                .build();

        ArrayList<Incident> result = (ArrayList<Incident>) mockIncidentService.findIncidents(query);

        assertEquals(1, result.size());
        assertEquals("Warehouse fire", result.get(0).getTitle());
        verify(mockIncidentRepository, times(1)).find(query);
    }

    @Test
    public void testFindIncidentsWithNoMatchesReturnsEmptyList() {
        when(mockIncidentRepository.find(any(IncidentQuery.class))).thenReturn(new ArrayList<>());

        ArrayList<Incident> result = (ArrayList<Incident>) mockIncidentService.findIncidents(
                IncidentQuery.BuilderFactory().build());

        assertTrue(result.isEmpty());
    }
    @Test(expected = IllegalArgumentException.class)
    public void testFindIncidentsWithNullQueryThrows() {
        mockIncidentService.findIncidents(null);
    }

    //=================================
    //FIND BY USER ID tests
    //=================================

    @Test
    public void testFindByUserIdReturnsRepositoryResults() {
        ArrayList<Incident> stored = new ArrayList<>();
        stored.add(sampleIncident(1, "Mine"));
        when(mockIncidentRepository.findByUserID(3, 10)).thenReturn(stored);

        ArrayList<Incident> result = (ArrayList<Incident>) mockIncidentService.findIncidentsByUserId(3, 10);

        assertEquals(1, result.size());
        assertEquals("Mine", result.get(0).getTitle());
        verify(mockIncidentRepository, times(1)).findByUserID(3, 10);
    }

    @Test
    public void testFindByUserIdWithNullLimitIsAllowed() {
        when(mockIncidentRepository.findByUserID(3, null)).thenReturn(new ArrayList<>());

        ArrayList<Incident> result = (ArrayList<Incident>) mockIncidentService.findIncidentsByUserId(3, null);

        assertTrue(result.isEmpty());
        verify(mockIncidentRepository, times(1)).findByUserID(3, null);
    }

    @Test
    public void testFindByUserIdWithZeroIdThrowsAndNeverQueries() {
        try {
            mockIncidentService.findIncidentsByUserId(0, 5);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            verifyNoInteractions(mockIncidentRepository);
        }
    }

    @Test
    public void testFindByUserIdWithNegativeIdThrowsAndNeverQueries() {
        try {
            mockIncidentService.findIncidentsByUserId(-4, 5);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            verifyNoInteractions(mockIncidentRepository);
        }
    }

    @Test
    public void testFindByUserIdWithZeroLimitThrowsAndNeverQueries() {
        try {
            mockIncidentService.findIncidentsByUserId(3, 0);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            verifyNoInteractions(mockIncidentRepository);
        }
    }

    @Test
    public void testFindByUserIdWithNegativeLimitThrowsAndNeverQueries() {
        try {
            mockIncidentService.findIncidentsByUserId(3, -1);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            verifyNoInteractions(mockIncidentRepository);
        }
    }

    //=================================
    //DELETE return value tests
    //=================================

    @Test
    public void testDeleteReturnsTimeFromTheClockWhenRepoDeletes() {
        Instant fixed = Instant.parse("2026-01-15T10:30:00Z");
        IncidentService fixedService = new IncidentService(
                mockIncidentRepository, java.time.Clock.fixed(fixed, ZoneOffset.UTC));
        Incident open = sampleIncident(4, "Open");
        when(mockIncidentRepository.getById(4)).thenReturn(open);
        when(mockIncidentRepository.delete(4)).thenReturn(true);

        Instant result = fixedService.delete(4);

        assertEquals(fixed, result);
    }

    @Test
    public void testDeleteReturnsNullWhenRepoFailsToDelete() {
        Incident open = sampleIncident(4, "Open");
        when(mockIncidentRepository.getById(4)).thenReturn(open);
        when(mockIncidentRepository.delete(4)).thenReturn(false);

        assertNull(mockIncidentService.delete(4));
    }
}
