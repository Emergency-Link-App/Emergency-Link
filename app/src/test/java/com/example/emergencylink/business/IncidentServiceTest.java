package com.example.emergencylink.business;

import static org.junit.Assert.assertEquals;

import com.example.emergencylink.data.fake.StubIncidentRepository;
import com.example.emergencylink.business.services.IncidentService;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentType;
import org.junit.Test;
public class IncidentServiceTest {

    @Test(expected = IllegalArgumentException.class)
    public void addWithExistingId(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(1000, "Test","test", IncidentType.EMT);
        service.add(i);
    }

    @Test(expected = IllegalArgumentException.class)
    public void addWithNullType(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(0, "Test","test", null);
        service.add(i);
    }

    @Test(expected = IllegalArgumentException.class)
    public void addWithNullTitle(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(0, null,"test", IncidentType.EMT);
        service.add(i);
    }

    @Test(expected = IllegalArgumentException.class)
    public void addWithNullLocation(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(0, "Test",null, IncidentType.EMT);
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

    @Test(expected = IllegalArgumentException.class)
    public void add_with_empty_title(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(0, "","Test", IncidentType.EMT);
        service.add(i);
    }

    @Test(expected = IllegalArgumentException.class)
    public void add_with_empty_location(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(0, "Test","", IncidentType.EMT);
        service.add(i);
    }

    @Test(expected = IllegalArgumentException.class)
    public void delete_InvalidId_throws_exception(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(10, "Test","123", IncidentType.EMT);
        service.delete(i.getId());
    }

    //Delete Tests
    @Test()
    public void delete(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        Incident i = service.add(new Incident(0,"123","123",IncidentType.EMT));
        //Act
        service.delete(i.getId());
    }

    @Test(expected = IllegalArgumentException.class)
    public void get_valid(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident added = service.add(new Incident(0, "Test",null, IncidentType.EMT));
        Incident result = service.getById(added.getId());

        //check
        assertEquals(added,result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void get_invalid_id_throws_exception(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident added = service.add(new Incident(0, "Test",null, IncidentType.EMT));
        Incident result = service.getById(-1);

        //check
        assertEquals(added,result);
    }
    @Test(expected = IllegalArgumentException.class)
    public void get_item_not_found_returns_null(){
        Incident expected = null;

        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident result = service.getById(10);

        //check
        assertEquals(expected,result);
    }

    public void get_all(){
        int expected = 2;
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        service.add(new Incident(0, "Test",null, IncidentType.EMT));
        service.add(new Incident(0, "Test",null, IncidentType.EMT));

        //check
        int result = service.getAll().size();
        assertEquals(expected,result);
    }


    @Test(expected = IllegalArgumentException.class)
    public void get_valid(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident added = service.add(new Incident(0, "Test",null, IncidentType.EMT));
        Incident result = service.getById(added.getId());

        //check
        assertEquals(added,result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void get_invalid_id_throws_exception(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident added = service.add(new Incident(0, "Test",null, IncidentType.EMT));
        Incident result = service.getById(-1);

        //check
        assertEquals(added,result);
    }
    @Test(expected = IllegalArgumentException.class)
    public void get_item_not_found_returns_null(){
        Incident expected = null;

        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident result = service.getById(10);

        //check
        assertEquals(expected,result);
    }

    public void get_all(){
        int expected = 2;
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        service.add(new Incident(0, "Test",null, IncidentType.EMT));
        service.add(new Incident(0, "Test",null, IncidentType.EMT));

        //check
        int result = service.getAll().size();
        assertEquals(expected,result);
    }

}
