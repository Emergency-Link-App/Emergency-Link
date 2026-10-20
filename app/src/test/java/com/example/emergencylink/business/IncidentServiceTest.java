package com.example.emergencylink.business;

import static org.junit.Assert.assertEquals;
import com.example.emergencylink.Exceptions.*;
import com.example.emergencylink.data.fake.StubIncidentRepository;
import com.example.emergencylink.business.services.IncidentService;
import com.example.emergencylink.objects.FirstResponder;
import com.example.emergencylink.objects.FirstResponderStatus;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import org.junit.Test;
public class IncidentServiceTest {

    //=============================
    //ADD tests
    //=============================


    @Test(expected = IdAlreadyExists.class)
    public void add_with_existing_id(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(1000, "Test","Test","Test", IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW);
        service.add(i);
    }

    @Test(expected = InvalidIncidentException.class)
    public void add_with_null_type(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(0,"Test", "Test","Test",IncidentStatus.NEW, null, IncidentPriority.LOW);
        service.add(i);
    }

    @Test(expected = InvalidIncidentException.class)
    public void add_with_null_title(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(0, null, "Test","Test",IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW);
        service.add(i);
    }

    @Test(expected = InvalidIncidentException.class)
    public void add_with_null_location(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(0, "Test","Test",null,IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW);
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

    @Test(expected = InvalidIncidentException.class)
    public void add_with_empty_title(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(0, "","Test","Test", IncidentStatus.NEW,IncidentType.EMT, IncidentPriority.LOW);
        service.add(i);
    }

    @Test(expected = InvalidIncidentException.class)
    public void add_with_empty_location(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(0, "Test","Test","" ,IncidentStatus.NEW,IncidentType.EMT, IncidentPriority.LOW);
        service.add(i);
    }

    @Test
    public void add_with_priority_successfully() {
        // Arrange
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

        Incident incident = new Incident(
                0,
                "Test",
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
    public void copy_constructor_preserves_priority() {
        // Arrange
        Incident original = new Incident(
                0,
                "Test",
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
    public void add_with_null_priority() {
        // Arrange
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

        Incident incident = new Incident(
                0,
                "Test",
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
    public void get_invalid_id_throws_exception(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident added = service.add(new Incident(0, "Test","Test","Test",IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW));
        Incident result = service.getById(-1);

        //check
        assertEquals(added,result);
    }
    @Test
    public void get_incident_not_found_returns_null(){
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
        service.add(new Incident(0, "Test","Test","Test", IncidentStatus.NEW,IncidentType.EMT, IncidentPriority.LOW));
        service.add(new Incident(0, "Test","Test","Test",IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW));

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
        Incident i = service.add(new Incident(0,"123","123","Test",IncidentStatus.NEW,IncidentType.EMT, IncidentPriority.LOW));
        //Act
        service.delete(i.getId());
    }


    @Test(expected = IncidentDoesNotExistException.class)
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
        service.add(new Incident(0, "Test","Test","Test",IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW));

        service.delete(1);
    }

    //=================================
    //Test for updates
    //=================================

    @Test
    public void update_status_successfully() {
        // Arrange
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

        Incident added = service.add(
                new Incident(0, "Test", "Test","Test", IncidentStatus.NEW,
                        IncidentType.EMT, IncidentPriority.LOW)
        );

        // Act
        Incident result = service.updateStatus(added.getId(), IncidentStatus.IN_PROGRESS);

        // Assert
        assertEquals(IncidentStatus.IN_PROGRESS, result.getStatus());
    }

    @Test(expected = IllegalArgumentException.class)
    public void update_null_status_throws_exception() {
        // Arrange
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

        Incident added = service.add(
                new Incident(
                        0, "Test", "Test","Test",
                        IncidentStatus.NEW,
                        IncidentType.EMT , IncidentPriority.LOW
                )
        );

        // Act
        service.updateStatus(added.getId(), null);
    }

    @Test(expected = InvalidIdException.class)
    public void update_invalid_id_throws_exception() {
        // Arrange
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

        // Act
        service.updateStatus(0, IncidentStatus.NEW);
    }

    @Test(expected = IncidentDoesNotExistException.class)
    public void update_nonexistent_incident_throws_exception() {
        // Arrange
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

        // Act
        service.updateStatus(1, IncidentStatus.NEW);
    }

    //=================================
    //Test for priority updates
    //=================================

    @Test
    public void update_priority_successfully() {
        // Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());

        Incident added = service.add(
                new Incident(
                        0, "Test", "Test","Test",
                        IncidentStatus.NEW,
                        IncidentType.EMT, IncidentPriority.LOW
                )
        );

        // Act
        Incident result = service.updatePriority(added.getId(), IncidentPriority.HIGH);

        // Assert
        assertEquals(IncidentPriority.HIGH, result.getPriority());
    }

    @Test
    public void update_priority_which_is_already_high() {
        // Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());

        Incident added = service.add(
                new Incident(
                        0, "Test", "Test","Test",
                        IncidentStatus.NEW,
                        IncidentType.EMT, IncidentPriority.HIGH
                )
        );

        // Act
        Incident result = service.updatePriority(added.getId(), IncidentPriority.HIGH);

        // Assert
        assertEquals(IncidentPriority.HIGH, result.getPriority());
    }

    @Test(expected = IllegalArgumentException.class)
    public void update_null_priority_throws_exception() {
        // Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());

        Incident added = service.add(
                new Incident(
                        0, "Test", "Test","Test",
                        IncidentStatus.NEW,
                        IncidentType.EMT , IncidentPriority.LOW
                )
        );

        // Act
        service.updatePriority(added.getId(), null);
    }

    @Test(expected = InvalidIdException.class)
    public void update_priority_invalid_id_throws_exception() {
        // Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());

        // Act
        service.updatePriority(0, IncidentPriority.LOW);
    }

    @Test(expected = IncidentDoesNotExistException.class)
    public void update_priority_nonexistent_incident_throws_exception() {
        // Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());

        // Act
        service.updatePriority(1, IncidentPriority.HIGH);
    }

    //==================================================
    //Test for Incident Information Updates
    //===================================================
    @Test
    public void update_info_successfully() {
        // Arrange
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

        Incident added = service.add(
                new Incident(
                        0, "Old title", "Old description","Old location",
                        IncidentStatus.NEW,
                        IncidentType.EMT,
                        IncidentPriority.LOW
                )
        );

        // Act
        Incident result = service.updateInfo(
                added.getId(),
                "Updated title",
                "Updated description",
                "Updated location"
        );

        // Assert
        assertEquals("Updated title", result.getTitle());
        assertEquals("Updated description", result.getDescription());
        assertEquals("Updated location", result.getLocation());
    }

    @Test(expected = IllegalArgumentException.class)
    public void update_info_with_null_description_throws_exception() {
        // Arrange
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

        Incident added = service.add(
                new Incident(
                        0, "Old title", "Old description", "Old location",
                        IncidentStatus.NEW,
                        IncidentType.EMT,
                        IncidentPriority.LOW
                )
        );

        // Act
        service.updateInfo(
                added.getId(), "Old hut", null, "Location"
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void update_info_with_null_title_throws_exception() {
        // Arrange
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

        Incident added = service.add(
                new Incident(
                        0, "Old title", "Old description","Old location",
                        IncidentStatus.NEW,
                        IncidentType.EMT,
                        IncidentPriority.LOW
                )
        );

        // Act
        service.updateInfo(
                added.getId(), null, "Description", "Location"
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void update_info_with_null_location_throws_exception() {
        // Arrange
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

        Incident added = service.add(
                new Incident(
                        0, "Old title", "Old description", "Old location",
                        IncidentStatus.NEW,
                        IncidentType.EMT,
                        IncidentPriority.LOW
                )
        );

        // Act
        service.updateInfo(
                added.getId(), "Title", "Description", null
        );
    }

    @Test(expected = InvalidIncidentException.class)
    public void update_info_with_empty_title_throws_exception() {
        // Arrange
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

        Incident added = service.add(
                new Incident(
                        0, "Old title", "Old description","Old location",
                        IncidentStatus.NEW,
                        IncidentType.EMT,
                        IncidentPriority.LOW
                )
        );

        // Act
        service.updateInfo(
                added.getId(), "", "Description", "Location"
        );
    }

    @Test(expected = InvalidIncidentException.class)
    public void update_info_with_empty_location_throws_exception() {
        // Arrange
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

        Incident added = service.add(
                new Incident(
                        0, "Old title", "Old location","Old location",
                        IncidentStatus.NEW,
                        IncidentType.EMT,
                        IncidentPriority.LOW
                )
        );

        // Act
        service.updateInfo(
                added.getId(), "Title", "Description", ""
        );
    }

    @Test(expected = InvalidIdException.class)
    public void update_info_with_invalid_id_throws_exception() {
        // Arrange
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

        // Act
        service.updateInfo(
                0, "Title", "Description", "Location"
        );
    }

    @Test(expected = IncidentDoesNotExistException.class)
    public void update_info_with_nonexistent_incident_throws_exception() {
        // Arrange
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

        // Act
        service.updateInfo(
                999, "Title", "Description", "Location"
        );
    }


    // ==============================================
    // Tests for First Responder Assignment
    // ==============================================


    @Test
    public void assign_first_responder_successfully() {
        // Arrange
        StubIncidentRepository repo = new StubIncidentRepository();
        IncidentService service = new IncidentService(repo);

        Incident incident = new Incident(
                1, "test", "test","Test",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.HIGH
        );
        repo.add(incident);

        FirstResponder responder = new FirstResponder(
                1, "test", "test", IncidentType.EMT
        );
        responder.setStatus(FirstResponderStatus.Available);

        // Act
        service.assignFirstResponder(incident.getId(), responder);

        // Check
        assertEquals(IncidentStatus.IN_PROGRESS, incident.getStatus());
        assertEquals(1, incident.getAssignedResponders().size());
        assertEquals((Integer)responder.getId(), incident.getAssignedResponders().get(0));
    }

    @Test(expected = InvalidIdException.class)
    public void assign_first_responder_invalid_incident_id_throws_exception() {
        // Arrange
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

        FirstResponder responder = new FirstResponder(
                1, "test", "test", IncidentType.EMT
        );

        // Act
        service.assignFirstResponder(0, responder);
    }

    @Test(expected = IncidentDoesNotExistException.class)
    public void assign_first_responder_nonexistent_incident_throws_exception() {
        // Arrange
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

        FirstResponder responder = new FirstResponder(
                1, "test", "test", IncidentType.EMT
        );

        // Act
        service.assignFirstResponder(999, responder);
    }

    @Test(expected = IllegalArgumentException.class)
    public void assign_first_responder_null_user_throws_exception() {
        // Arrange
        StubIncidentRepository repo = new StubIncidentRepository();
        IncidentService service = new IncidentService(repo);

        Incident incident = new Incident(
                1, "test", "test","Test",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.HIGH
        );
        repo.add(incident);

        // Act
        service.assignFirstResponder(incident.getId(), null);
    }

    @Test(expected = FirstResponderUnavailableException.class)
    public void assign_unavailable_first_responder_throws_exception() {
        // Arrange
        StubIncidentRepository repo = new StubIncidentRepository();
        IncidentService service = new IncidentService(repo);

        Incident incident = new Incident(
                1, "test", "test","Test",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.HIGH
        );
        repo.add(incident);

        FirstResponder responder = new FirstResponder(
                1, "test", "test", IncidentType.EMT
        );
        responder.setStatus(FirstResponderStatus.Unavailable);

        // Act
        service.assignFirstResponder(incident.getId(), responder);
    }

    @Test(expected = FirstResponderUnavailableException.class)
    public void assign_first_responder_already_responding_throws_exception() {
        // Arrange
        StubIncidentRepository repo = new StubIncidentRepository();
        IncidentService service = new IncidentService(repo);

        Incident incident = new Incident(
                1, "test", "test","Test",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.HIGH
        );
        repo.add(incident);

        FirstResponder responder = new FirstResponder(
                1, "test", "test", IncidentType.EMT
        );
        responder.setStatus(FirstResponderStatus.Responding);

        // Act
        service.assignFirstResponder(incident.getId(), responder);
    }

    @Test
    public void assign_multiple_first_responders_to_same_incident_successfully() {
        // Arrange
        StubIncidentRepository repo = new StubIncidentRepository();
        IncidentService service = new IncidentService(repo);

        Incident incident = new Incident(
                1, "test", "test","Test",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.HIGH
        );
        repo.add(incident);

        FirstResponder responder1 = new FirstResponder(
                1, "Alex", "Smith", IncidentType.EMT
        );
        responder1.setStatus(FirstResponderStatus.Available);

        FirstResponder responder2 = new FirstResponder(
                2, "Sam", "Jones", IncidentType.EMT
        );
        responder2.setStatus(FirstResponderStatus.Available);

        // Act
        service.assignFirstResponder(incident.getId(), responder1);
        service.assignFirstResponder(incident.getId(), responder2);

        // Check
        assertEquals(IncidentStatus.IN_PROGRESS, incident.getStatus());
        assertEquals(2, incident.getAssignedResponders().size());
        assertEquals((Integer)responder1.getId(), incident.getAssignedResponders().get(0));
        assertEquals((Integer)responder2.getId(), incident.getAssignedResponders().get(1));
    }

    @Test
    public void assign_first_responder_to_incident_already_in_progress_successfully() {
        // Arrange
        StubIncidentRepository repo = new StubIncidentRepository();
        IncidentService service = new IncidentService(repo);

        Incident incident = new Incident(
                1, "test", "test","Test",
                IncidentStatus.IN_PROGRESS, IncidentType.EMT, IncidentPriority.HIGH
        );
        repo.add(incident);

        FirstResponder responder = new FirstResponder(
                1, "test", "test", IncidentType.EMT
        );
        responder.setStatus(FirstResponderStatus.Available);

        // Act
        service.assignFirstResponder(incident.getId(), responder);

        // Check
        assertEquals(IncidentStatus.IN_PROGRESS, incident.getStatus());
        assertEquals(1, incident.getAssignedResponders().size());
        assertEquals((Integer)responder.getId(), incident.getAssignedResponders().get(0));
    }


    // ==============================================
    // Tests for Updating Incidents
    // ==============================================

    @Test
    public void update_incident_successfully() {
        // Arrange
        StubIncidentRepository repo = new StubIncidentRepository();
        IncidentService service = new IncidentService(repo);

        Incident existingIncident = new Incident(
                1, "Old title", "Old description","Old location",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW
        );
        repo.add(existingIncident);

        Incident newIncident = new Incident(
                1, "New title", "New description", "New location",
                IncidentStatus.IN_PROGRESS, IncidentType.EMT, IncidentPriority.HIGH
        );

        // Act
        Incident result = service.updateIncident(newIncident);

        // Check
        assertEquals(1, result.getId());
        assertEquals("New title", result.getTitle());
        assertEquals("New description", result.getDescription());
        assertEquals("New location", result.getLocation());
        assertEquals(IncidentStatus.IN_PROGRESS, result.getStatus());
        assertEquals(IncidentType.EMT, result.getType());
        assertEquals(IncidentPriority.HIGH, result.getPriority());

        Incident savedIncident = repo.getById(1);
        assertEquals("New title", savedIncident.getTitle());
        assertEquals("New description", savedIncident.getDescription());
        assertEquals("New location", savedIncident.getLocation());
        assertEquals(IncidentStatus.IN_PROGRESS, savedIncident.getStatus());
        assertEquals(IncidentType.EMT, savedIncident.getType());
        assertEquals(IncidentPriority.HIGH, savedIncident.getPriority());
    }

    @Test(expected = IncidentDoesNotExistException.class)
    public void update_incident_nonexistent_id_throws_exception() {
        // Arrange
        StubIncidentRepository repo = new StubIncidentRepository();
        IncidentService service = new IncidentService(repo);

        Incident newIncident = new Incident(
                999, "New title", "New location","New location",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.HIGH
        );

        // Act
        service.updateIncident(newIncident);
    }

    @Test(expected = IllegalArgumentException.class)
    public void update_null_incident_throws_exception() {
        // Arrange
        StubIncidentRepository repo = new StubIncidentRepository();
        IncidentService service = new IncidentService(repo);

        // Act
        service.updateIncident(null);
    }

    @Test(expected = InvalidIdException.class)
    public void update_incident_invalid_id_throws_exception() {
        // Arrange
        StubIncidentRepository repo = new StubIncidentRepository();
        IncidentService service = new IncidentService(repo);

        Incident newIncident = new Incident(
                0, "New title", "New description","New location",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.HIGH
        );

        // Act
        service.updateIncident(newIncident);
    }

}
