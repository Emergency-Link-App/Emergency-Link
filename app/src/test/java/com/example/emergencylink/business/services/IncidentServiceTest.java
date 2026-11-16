package com.example.emergencylink.business.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.emergencylink.Exceptions.*;
import com.example.emergencylink.objects.IncidentSortOption;
import com.example.emergencylink.persistence.fake.StubIncidentRepository;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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


        //Arrange
        IncidentService service = new IncidentService(new StubIncidentRepository());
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

    //=============================
//Extra add/get/update tests
//=============================

    @Test(expected = InvalidIncidentException.class)
    public void addWithNullStatus(){
        IncidentService service = new IncidentService(new StubIncidentRepository());
        service.add(new Incident(0, "Test", "Test", "Test", null, IncidentType.EMT, IncidentPriority.LOW));
    }

    @Test(expected = InvalidIdException.class)
    public void getZeroIdThrowsException(){
        IncidentService service = new IncidentService(new StubIncidentRepository());
        service.getById(0);
    }

    @Test
    public void rejectedUpdateLeavesStoredIncidentUnchanged() {
        IncidentService service = new IncidentService(new StubIncidentRepository());
        Incident original = service.add(new Incident(
                0, "Original", "Description", "Location",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW));

        try {
            service.update(new Incident(original.getId(), "", "Description", "Location",
                    IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW));
        } catch (InvalidIncidentException expected) {
            // rejected
        }

        assertEquals("Original", service.getById(original.getId()).getTitle());
    }

//=============================
//FIND tests
//=============================

    // The stub repository may start with data, so these tests only look at the
// incidents they add themselves, all of which have a title starting with "F-".
    private IncidentService seededService() {
        IncidentService service = new IncidentService(new StubIncidentRepository());
        // Added in this order, so ids ascend: echo, Bravo, delta, Alpha, Charlie.
        addIncident(service, "F-echo",    IncidentType.FIRE,   IncidentStatus.NEW,         IncidentPriority.LOW);
        addIncident(service, "F-Bravo",   IncidentType.EMT,    IncidentStatus.IN_PROGRESS, IncidentPriority.CRITICAL);
        addIncident(service, "F-delta",   IncidentType.POLICE, IncidentStatus.RESOLVED,    IncidentPriority.HIGH);
        addIncident(service, "F-Alpha",   IncidentType.FIRE,   IncidentStatus.NEW,         IncidentPriority.HIGH);
        addIncident(service, "F-Charlie", IncidentType.EMT,    IncidentStatus.IN_PROGRESS, IncidentPriority.MEDIUM);
        return service;
    }

    private void addIncident(IncidentService service, String title, IncidentType type,
                             IncidentStatus status, IncidentPriority priority) {
        service.add(new Incident(0, title, "Description", "Location", status, type, priority));
    }

    // Titles of just the incidents added by seededService(), in the order returned.
    private List<String> ours(List<Incident> incidents) {
        List<String> titles = new ArrayList<>();
        for (Incident incident : incidents) {
            if (incident.getTitle().startsWith("F-")) {
                titles.add(incident.getTitle());
            }
        }
        return titles;
    }

    private List<String> found(IncidentService service, IncidentType type, IncidentStatus status,
                               IncidentPriority priority, IncidentSortOption sort) {
        return ours(service.find(type, status, priority, sort));
    }

    @Test
    public void findWithNoFiltersReturnsAllAdded() {
        IncidentService service = seededService();

        assertEquals(Arrays.asList("F-echo", "F-Bravo", "F-delta", "F-Alpha", "F-Charlie"),
                found(service, null, null, null, IncidentSortOption.OLDEST_FIRST));
    }

    @Test
    public void findFiltersByType() {
        IncidentService service = seededService();

        assertEquals(Arrays.asList("F-echo", "F-Alpha"),
                found(service, IncidentType.FIRE, null, null, IncidentSortOption.OLDEST_FIRST));
    }

    @Test
    public void findFiltersByStatus() {
        IncidentService service = seededService();

        assertEquals(Arrays.asList("F-delta"),
                found(service, null, IncidentStatus.RESOLVED, null, IncidentSortOption.OLDEST_FIRST));
    }

    @Test
    public void findFiltersByPriority() {
        IncidentService service = seededService();

        assertEquals(Arrays.asList("F-delta", "F-Alpha"),
                found(service, null, null, IncidentPriority.HIGH, IncidentSortOption.OLDEST_FIRST));
    }

    @Test
    public void findCombinesFiltersWithAnd() {
        IncidentService service = seededService();

        assertEquals(Arrays.asList("F-Alpha"),
                found(service, IncidentType.FIRE, null, IncidentPriority.HIGH, IncidentSortOption.OLDEST_FIRST));
    }

    @Test
    public void findWithNoMatchesReturnsNoneOfOurs() {
        IncidentService service = seededService();

        assertTrue(found(service, IncidentType.POLICE, IncidentStatus.NEW, null,
                IncidentSortOption.OLDEST_FIRST).isEmpty());
    }

    @Test
    public void findSortsByPriorityHighFirstWithNewestTiebreaker() {
        IncidentService service = seededService();

        assertEquals(Arrays.asList("F-Bravo", "F-Alpha", "F-delta", "F-Charlie", "F-echo"),
                found(service, null, null, null, IncidentSortOption.PRIORITY_HIGH_FIRST));
    }

    @Test
    public void findSortsByPriorityLowFirst() {
        IncidentService service = seededService();

        List<IncidentPriority> priorities = new ArrayList<>();
        for (Incident incident : service.find(null, null, null, IncidentSortOption.PRIORITY_LOW_FIRST)) {
            if (incident.getTitle().startsWith("F-")) {
                priorities.add(incident.getPriority());
            }
        }

        assertEquals(Arrays.asList(IncidentPriority.LOW, IncidentPriority.MEDIUM,
                IncidentPriority.HIGH, IncidentPriority.HIGH, IncidentPriority.CRITICAL), priorities);
    }

    @Test
    public void findSortsNewestAndOldestFirst() {
        IncidentService service = seededService();

        assertEquals(Arrays.asList("F-Charlie", "F-Alpha", "F-delta", "F-Bravo", "F-echo"),
                found(service, null, null, null, IncidentSortOption.NEWEST_FIRST));
        assertEquals(Arrays.asList("F-echo", "F-Bravo", "F-delta", "F-Alpha", "F-Charlie"),
                found(service, null, null, null, IncidentSortOption.OLDEST_FIRST));
    }

    @Test
    public void findSortsByStatusFirstOptions() {
        IncidentService service = seededService();

        assertEquals(Arrays.asList("F-Alpha", "F-echo", "F-Bravo", "F-Charlie", "F-delta"),
                found(service, null, null, null, IncidentSortOption.STATUS_NEW_FIRST));
        assertEquals(Arrays.asList("F-Bravo", "F-Charlie", "F-Alpha", "F-echo", "F-delta"),
                found(service, null, null, null, IncidentSortOption.STATUS_IN_PROGRESS_FIRST));
        assertEquals(Arrays.asList("F-delta", "F-Alpha", "F-echo", "F-Bravo", "F-Charlie"),
                found(service, null, null, null, IncidentSortOption.STATUS_RESOLVED_FIRST));
    }

    @Test
    public void findSortsByTitleIgnoringCase() {
        IncidentService service = seededService();

        assertEquals(Arrays.asList("F-Alpha", "F-Bravo", "F-Charlie", "F-delta", "F-echo"),
                found(service, null, null, null, IncidentSortOption.TITLE));
    }

    @Test
    public void findWithNullSortUsesPriorityHighFirst() {
        IncidentService service = seededService();

        assertEquals(Arrays.asList("F-Bravo", "F-Alpha", "F-delta", "F-Charlie", "F-echo"),
                found(service, null, null, null, null));
    }
}
