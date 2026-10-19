package com.example.emergencylink.business;

import static org.junit.Assert.assertEquals;
import com.example.emergencylink.Exceptions.*;
import com.example.emergencylink.data.fake.StubIncidentRepository;
import com.example.emergencylink.business.services.IncidentService;
import com.example.emergencylink.objects.FirstResponder;
import com.example.emergencylink.objects.CallStatus;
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
        Incident i = new Incident(1000, "Test","Test","Test", IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW);
        service.add(i);
    }

    @Test(expected = InvalidIncidentException.class)
    public void addWithNullType(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(0,"Test", "Test","Test",IncidentStatus.NEW, null, IncidentPriority.LOW);
        service.add(i);
    }

    @Test(expected = InvalidIncidentException.class)
    public void addWithNullTitle(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(0, null, "Test","Test",IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW);
        service.add(i);
    }

    @Test(expected = InvalidIncidentException.class)
    public void addWithNullDescription(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(0, "Test", null,"Test",IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW);
        service.add(i);
    }

    @Test(expected = InvalidIncidentException.class)
    public void addWithNullLocation(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(0, "Test","Test",null,IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW);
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
        Incident i = new Incident(0, "","Test","Test", IncidentStatus.NEW,IncidentType.EMT, IncidentPriority.LOW);
        service.add(i);
    }

    @Test(expected = InvalidIncidentException.class)
    public void addWithEmptyLocation(){
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident i = new Incident(0, "Test","Test","", IncidentStatus.NEW,IncidentType.EMT, IncidentPriority.LOW);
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
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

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
        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
        //Act
        Incident added = service.add(new Incident(0, "Test","Test","Test",IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW));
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
        service.add(new Incident(0, "Test","Test","Test",IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW));

        service.delete(1);
    }

    //=================================
    //Test for updates
    //=================================

    @Test
    public void updateSuccessfully() {

        //Arrange
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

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
        Incident result = service.update(updated);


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
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

        //act
        service.update(null);
    }

    @Test(expected = InvalidIdException.class)
    public void updateInvalidIdThrowsException() {
        //arrange
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

        Incident invalid = new Incident(
                0, "Test", "Description", "Location",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW
        );

        //act
        service.update(invalid);
    }

    @Test(expected = IncidentDoesNotExistException.class)
    public void updateNonexistentIncidentThrowsException() {

        //Arrange
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

        Incident missing = new Incident(
                100, "Test", "Description", "Location",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW
        );

        //Act
        service.update(missing);
    }

    @Test(expected = InvalidIncidentException.class)
    public void updateNullTitleThrowsException() {
        //Arrange
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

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

    //=================================
    // Tests for memento / undo
    //=================================

    @Test
    public void undoUpdateRestoresPreviousState() {

        //Arrange
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

        Incident original = service.add(new Incident(
                0, "Original", "Original description", "Original location",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW
        ));

        Incident updated = new Incident(
                original.getId(),
                "Updated", "Updated description", "New location",
                IncidentStatus.RESOLVED, IncidentType.EMT, IncidentPriority.HIGH
        );

        //Act
        service.update(updated);
        Incident restored = service.undoUpdate(original.getId());

        //Assert
        assertEquals("Original", restored.getTitle());
        assertEquals("Original description", restored.getDescription());
        assertEquals("Original location", restored.getLocation());
        assertEquals(IncidentStatus.NEW, restored.getStatus());
        assertEquals(IncidentPriority.LOW, restored.getPriority());
    }

    @Test
    public void undoMultipleUpdatesRestoresInReverseOrder() {
        //Arrange
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

        Incident original = service.add(new Incident(
                0, "Version 1", "Description 1", "Location 1",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW
        ));

        //Act
        service.update(new Incident(
                original.getId(),
                "Version 2", "Description 2", "Location 2",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.MEDIUM
        ));

        service.update(new Incident(
                original.getId(),
                "Version 3", "Description 3", "Location 3",
                IncidentStatus.RESOLVED, IncidentType.EMT, IncidentPriority.HIGH
        ));

        //Assert
        assertEquals("Version 2",
                service.undoUpdate(original.getId()).getTitle());

        assertEquals("Version 1",
                service.undoUpdate(original.getId()).getTitle());
    }

    @Test
    public void undoHistoryIsSeparateForEachIncident() {

        //Arrange
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

        Incident first = service.add(new Incident(
                0, "First", "Description", "Location",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW
        ));

        Incident second = service.add(new Incident(
                0, "Second", "Description", "Location",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW
        ));

        //Act
        service.update(new Incident(
                first.getId(),
                "First updated", "Description", "Location",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW
        ));

        service.update(new Incident(
                second.getId(),
                "Second updated", "Description", "Location",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW
        ));

        //Assert
        assertEquals("First",
                service.undoUpdate(first.getId()).getTitle());

        assertEquals("Second updated",
                service.getById(second.getId()).getTitle());
    }

    @Test(expected = IllegalStateException.class)
    public void undoWithoutPreviousUpdateThrowsException() {

        //Arrange
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

        Incident incident = service.add(new Incident(
                0, "Test", "Description", "Location",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW
        ));

        //Act
        service.undoUpdate(incident.getId());
    }

    @Test(expected = InvalidIdException.class)
    public void undoInvalidIdThrowsException() {
        //Arrange
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

        //Act
        service.undoUpdate(0);
    }

    @Test(expected = IncidentDoesNotExistException.class)
    public void undoNonexistentIncidentThrowsException() {
        //Arrange
        IncidentService service =
                new IncidentService(new StubIncidentRepository());

        //Act
        service.undoUpdate(100);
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
                1, "test","test", "test",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.HIGH
        );
        repo.add(incident);

        FirstResponder responder = new FirstResponder(
                1, "test", "test", IncidentType.EMT
        );
        responder.setStatus(CallStatus.Available);

        // Act
        service.assignFirstResponder(incident.getId(), responder);

        // Check
        assertEquals(IncidentStatus.IN_PROGRESS, incident.getStatus());
        assertEquals(CallStatus.Responding, responder.getStatus());
        assertEquals(1, incident.getAssignedResponders().size());
        assertEquals(responder, incident.getAssignedResponders().get(0));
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
                1, "test","test", "test",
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
                1, "test","test", "test",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.HIGH
        );
        repo.add(incident);

        FirstResponder responder = new FirstResponder(
                1, "test", "test", IncidentType.EMT
        );
        responder.setStatus(CallStatus.Unavailable);

        // Act
        service.assignFirstResponder(incident.getId(), responder);
    }

    @Test(expected = FirstResponderUnavailableException.class)
    public void assign_first_responder_already_responding_throws_exception() {
        // Arrange
        StubIncidentRepository repo = new StubIncidentRepository();
        IncidentService service = new IncidentService(repo);

        Incident incident = new Incident(
                1, "test","test", "test",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.HIGH
        );
        repo.add(incident);

        FirstResponder responder = new FirstResponder(
                1, "test", "test", IncidentType.EMT
        );
        responder.setStatus(CallStatus.Responding);

        // Act
        service.assignFirstResponder(incident.getId(), responder);
    }

    @Test
    public void assign_multiple_first_responders_to_same_incident_successfully() {
        // Arrange
        StubIncidentRepository repo = new StubIncidentRepository();
        IncidentService service = new IncidentService(repo);

        Incident incident = new Incident(
                1, "test","test", "test",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.HIGH
        );
        repo.add(incident);

        FirstResponder responder1 = new FirstResponder(
                1, "Alex", "Smith", IncidentType.EMT
        );
        responder1.setStatus(CallStatus.Available);

        FirstResponder responder2 = new FirstResponder(
                2, "Sam", "Jones", IncidentType.EMT
        );
        responder2.setStatus(CallStatus.Available);

        // Act
        service.assignFirstResponder(incident.getId(), responder1);
        service.assignFirstResponder(incident.getId(), responder2);

        // Check
        assertEquals(IncidentStatus.IN_PROGRESS, incident.getStatus());
        assertEquals(2, incident.getAssignedResponders().size());
        assertEquals(responder1, incident.getAssignedResponders().get(0));
        assertEquals(responder2, incident.getAssignedResponders().get(1));
        assertEquals(CallStatus.Responding, responder1.getStatus());
        assertEquals(CallStatus.Responding, responder2.getStatus());
    }

    @Test
    public void assign_first_responder_to_incident_already_in_progress_successfully() {
        // Arrange
        StubIncidentRepository repo = new StubIncidentRepository();
        IncidentService service = new IncidentService(repo);

        Incident incident = new Incident(
                1, "test","test", "test",
                IncidentStatus.IN_PROGRESS, IncidentType.EMT, IncidentPriority.HIGH
        );
        repo.add(incident);

        FirstResponder responder = new FirstResponder(
                1, "test", "test", IncidentType.EMT
        );
        responder.setStatus(CallStatus.Available);

        // Act
        service.assignFirstResponder(incident.getId(), responder);

        // Check
        assertEquals(IncidentStatus.IN_PROGRESS, incident.getStatus());
        assertEquals(1, incident.getAssignedResponders().size());
        assertEquals(responder, incident.getAssignedResponders().get(0));
        assertEquals(CallStatus.Responding, responder.getStatus());
    }
}
