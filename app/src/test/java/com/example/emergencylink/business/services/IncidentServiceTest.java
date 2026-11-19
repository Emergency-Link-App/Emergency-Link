package com.example.emergencylink.business.services;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.times;

import com.example.emergencylink.Exceptions.*;
import com.example.emergencylink.persistence.fake.StubIncidentRepository;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.persistence.interfaces.IncidentRepository;


import org.junit.Before;
import org.junit.Test;
import java.time.Clock;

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
}
