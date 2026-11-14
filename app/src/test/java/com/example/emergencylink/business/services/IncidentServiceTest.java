package com.example.emergencylink.business.services;

import static org.junit.Assert.assertEquals;
import com.example.emergencylink.Exceptions.*;
import com.example.emergencylink.persistence.fake.StubIncidentRepository;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;

import org.junit.Before;
import org.junit.Test;

import java.time.Clock;

public class IncidentServiceTest {
    IncidentService service;
    @Before
    public void tearDown(){
        this.service = new IncidentService(new StubIncidentRepository(), Clock.systemUTC());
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
        //Act
        Incident i = new Incident(0,"Test", "Test","Test",IncidentStatus.NEW, null, IncidentPriority.LOW);
        service.add(i);
    }

    @Test(expected = InvalidIncidentException.class)
    public void addWithNullTitle(){
        //Act
        Incident i = new Incident(0, null, "Test","Test",IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW);
        service.add(i);
    }

    @Test(expected = InvalidIncidentException.class)
    public void addWithNullDescription(){
        //Act
        Incident i = new Incident(0, "Test", null,"Test",IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW);
        service.add(i);
    }

    @Test(expected = InvalidIncidentException.class)
    public void addWithNullLocation(){
        //Act
        Incident i = new Incident(0, "Test","Test",null,IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW);
        service.add(i);
    }

    @Test(expected = IllegalArgumentException.class)
    public void addWithNullIncident(){
        //Act
        Incident i = null;
        service.add(i);
    }

    @Test(expected = InvalidIncidentException.class)
    public void addWithEmptyTitle(){
        //Act
        Incident i = new Incident(0, "","Test","Test", IncidentStatus.NEW,IncidentType.EMT, IncidentPriority.LOW);
        service.add(i);
    }

    @Test(expected = InvalidIncidentException.class)
    public void addWithEmptyLocation(){
        //Act
        Incident i = new Incident(0, "Test","Test","", IncidentStatus.NEW,IncidentType.EMT, IncidentPriority.LOW);
        service.add(i);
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
        Incident incident = new Incident(
                0,
                "Test",
                "Test","Test",
                IncidentStatus.NEW,
                IncidentType.EMT,
                null
        );

        // Act
        service.add(incident);
    }

    //=============================
    //GET tests
    //=============================


    @Test(expected = InvalidIdException.class)
    //Fixed this since you are hoping for an exception by ID. Setting type null would throw that exception.
    public void getInvalidIdThrowsException(){
        //Act
        Incident added = service.add(new Incident(0, "Test","Test","Test",IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW));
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
}
