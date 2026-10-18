package com.example.emergencylink.Business;

import static org.junit.Assert.assertEquals;

import com.example.emergencylink.data.fake.StubIncidentRepository;
import com.example.emergencylink.Business.services.IncidentService;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import org.junit.Test;
public class IncidentServiceTest {

    @Test(expected = IllegalArgumentException.class)
    public void add_with_existing_id(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(1000, "Test","Test", IncidentStatus.NEW, IncidentType.EMT);
        service.add(i);
    }

    @Test(expected = IllegalArgumentException.class)
    public void add_with_null_type(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(0,"Test", "Test",IncidentStatus.NEW, null);
        service.add(i);
    }

    @Test(expected = IllegalArgumentException.class)
    public void add_with_null_title(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(0, null, "Test",IncidentStatus.NEW, IncidentType.EMT);
        service.add(i);
    }

    @Test(expected = IllegalArgumentException.class)
    public void add_with_null_location(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(0, "Test",null,IncidentStatus.NEW, IncidentType.EMT);
        service.add(i);
    }

    @Test(expected = IllegalArgumentException.class)
    public void add_with_null_incident(){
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
        Incident i = new Incident(0, "","Test", IncidentStatus.NEW,IncidentType.EMT);
        service.add(i);
    }

    @Test(expected = IllegalArgumentException.class)
    public void add_with_empty_location(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(0, "Test","", IncidentStatus.NEW,IncidentType.EMT);
        service.add(i);
    }

    @Test(expected = IllegalArgumentException.class)
    public void delete_InvalidId_throws_exception(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(10, "Test","123",IncidentStatus.NEW, IncidentType.EMT);
        service.delete(i.getId());
    }

    //Delete Tests
    @Test()
    public void delete(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        Incident i = service.add(new Incident(0,"123","123",IncidentStatus.NEW,IncidentType.EMT));
        //Act
        service.delete(i.getId());
    }

    @Test(expected = IllegalArgumentException.class)
    //Fixed the test since it was get_valid, but expecting an error. So assuming a null status throws exception
    //Since in Validator status ==null throws exception
    public void get_invalid_status_null_throws_exception(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident added = service.add(new Incident(0,"Test", "Test",null, IncidentType.EMT));
        Incident result = service.getById(added.getId());

        //check
        assertEquals(added,result);
    }

    @Test(expected = IllegalArgumentException.class)
    //Fixed this since you are hoping for an exception by ID. Setting type null would throw that exception.
    public void get_invalid_id_throws_exception(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident added = service.add(new Incident(0, "Test","Test",IncidentStatus.NEW, IncidentType.EMT));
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
        Incident actual = service.getById(10);

        //check
        assertEquals(expected,actual);
    }

    @Test
    public void get_all(){
        int expected = 2;
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        service.add(new Incident(0, "Test","Test", IncidentStatus.NEW,IncidentType.EMT));
        service.add(new Incident(0, "Test","Test",IncidentStatus.NEW, IncidentType.EMT));

        //check
        int result = service.getAll().size();
        assertEquals(expected,result);
    }


    @Test(expected = IllegalArgumentException.class)
    public void delete_invalid_id_throws_exception(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        service.delete(10);
    }

    @Test
    public void delete_no_exception_thrown(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        service.add(new Incident(0, "Test","Test",IncidentStatus.NEW, IncidentType.EMT));

        service.delete(1);
    }

}
