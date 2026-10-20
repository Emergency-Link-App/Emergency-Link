package com.example.emergencylink.business;

import static org.junit.Assert.assertEquals;
import com.example.emergencylink.Exceptions.*;
import com.example.emergencylink.data.fake.StubIncidentRepository;
import com.example.emergencylink.business.services.IncidentService;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import org.junit.Test;
public class IncidentServiceTest {

    //=============================
    //ADD tests
    //=============================


    @Test(expected = IllegalArgumentException.class)
    public void addWithExistingId(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(1000, "Test","Test", IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW);
        service.add(i);
    }

    @Test(expected = InvalidIncidentException.class)
    public void addWithNullType(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(0,"Test", "Test",IncidentStatus.NEW, null, IncidentPriority.LOW);
        service.add(i);
    }

    @Test(expected = InvalidIncidentException.class)
    public void addWithNullTitle(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(0, null, "Test",IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW);
        service.add(i);
    }

    @Test(expected = InvalidIncidentException.class)
    public void addWithNullLocation(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(0, "Test",null,IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW);
        service.add(i);
    }

    @Test(expected = IllegalArgumentException.class)
    public void addWithNullIncident(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = null;
        service.add(i);
    }

    @Test(expected = InvalidIncidentException.class)
    public void addWithEmptyTitle(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(0, "","Test", IncidentStatus.NEW,IncidentType.EMT, IncidentPriority.LOW);
        service.add(i);
    }

    @Test(expected = InvalidIncidentException.class)
    public void addWithEmptyLocation(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(0, "Test","", IncidentStatus.NEW,IncidentType.EMT, IncidentPriority.LOW);
        service.add(i);
    }

    @Test
    public void addWithPrioritySuccessfully() {
        // Arrange
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

        Incident incident = new Incident(
                0,
                "Test",
                "Test",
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
                "Test",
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
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

        Incident incident = new Incident(
                0,
                "Test",
                "Test",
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
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident added = service.add(new Incident(0, "Test","Test",IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW));
        Incident result = service.getById(-1);

        //check
        assertEquals(added,result);
    }
    @Test
    public void getIncidentNotFoundReturnsNull(){
        Incident expected = null;

        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident actual = service.getById(10);

        //check
        assertEquals(expected,actual);
    }

    @Test
    public void getAll(){
        int expected = 2;
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        service.add(new Incident(0, "Test","Test", IncidentStatus.NEW,IncidentType.EMT, IncidentPriority.LOW));
        service.add(new Incident(0, "Test","Test",IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW));

        //check
        int result = service.getAll().size();
        assertEquals(expected,result);
    }

    //=============================
    //Tests for delete
    //=============================


    @Test()
    public void delete(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        Incident i = service.add(new Incident(0,"123","123",IncidentStatus.NEW,IncidentType.EMT, IncidentPriority.LOW));
        //Act
        service.delete(i.getId());
    }


    @Test(expected = IncidentDoesNotExistException.class)
    public void deleteInvalidIdThrowsException(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        service.delete(10);
    }

    @Test
    public void deleteNoExceptionThrown(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        service.add(new Incident(0, "Test","Test",IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW));

        service.delete(1);
    }

    //=================================
    //Test for updates
    //=================================

}
