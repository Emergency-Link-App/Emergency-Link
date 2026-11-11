package com.example.emergencylink.persistence.real;
import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.core.app.ApplicationProvider;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.persistence.testutil.TestIncident;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Optional;

public class SQLIncidentRepositoryTest{
    private static final String TEST_DB = "test_emergencylink.db";
    private SQLIncidentRepository repo;
    private AppDatabaseHelper dbHelper;
    private Context context;
    private SQLiteDatabase db;

    @Before
    public void setUp(){
        context = ApplicationProvider.getApplicationContext();
        context.deleteDatabase(TEST_DB);
        dbHelper = new AppDatabaseHelper(context, TEST_DB);
        db = dbHelper.getWritableDatabase();
        repo = new SQLIncidentRepository(dbHelper);
    }
    @After
    public void tearDown(){
        dbHelper.close();
        context.deleteDatabase(TEST_DB);
    }
    @Test
    public void testAddIncidentSetsId(){
        Incident test = TestIncident.anIncident().build();
        Incident result = repo.add(test);
        assertTrue(result.getId()>0);
    }

    @Test
    public void testAddIncidentReturnsOriginalItem(){
        Incident original = TestIncident.anIncident().build();

        Incident result = repo.add(original);

        assertEquals(original.getTitle(), result.getTitle());
        assertEquals(original.getLocation(), result.getLocation());
        assertEquals(original.getPriority(), result.getPriority());
        assertEquals(original.getDescription(), result.getDescription());
        assertEquals(original.getType(), result.getType());
    }

    @Test
    public void testAddIncidentWithRespondersPasses(){
        Incident original = TestIncident.anIncident().build();
        original.addAssignedResponder(1);
        original.addAssignedResponder(2);
        Incident result = repo.add(original);
        assertNotNull(result);
        assertNotNull(result.getAssignedResponders());
        assertFalse(result.getAssignedResponders().isEmpty());
        for (int userId:result.getAssignedResponders()) {
            assertTrue(original.getAssignedResponders().contains(userId));
        }
    }
    @Test
    public void testAddMultipleIncidentsGetDifferentIds(){
        Incident orig1 = TestIncident.anIncident().build();
        Incident orig2 = TestIncident.anIncident().build();
        Incident result1 = repo.add(orig1);
        Incident result2 = repo.add(orig2);
        assertTrue(result2.getId()!=result1.getId());
    }
    @Test(expected = IllegalArgumentException.class)
    public void testAddWithNullThrowsException(){
        repo.add(null);
    }

    @Test
    public void testGetAllRetrievesIncidents(){
        int added1 = addTestIncident(IncidentType.EMT.name(),IncidentStatus.NEW.name());
        int added2 = addTestIncident(IncidentType.FIRE.name(),IncidentStatus.NEW.name());
        ArrayList<Incident> results = repo.getAll();
        Incident  result1 = results.stream()
                .filter(e->e.getId() == added1)
                .findFirst()
                .orElse(null);
        Incident result2 = results.stream()
                .filter(e->e.getId() == added2)
                .findFirst().orElse(null);

        assertNotNull(result1);
        assertNotNull(result2);
        assertEquals(IncidentType.EMT,result1.getType());
        assertEquals(IncidentType.FIRE, result2.getType());

    }

    @Test
    public void getByIdRetrievesIncident(){
        int added = addTestIncident(IncidentType.EMT.name(), IncidentStatus.NEW.name());

        Incident result = repo.getById(added);
        assertNotNull(result);
    }

    @Test
    public void getByIdReturnsNoIncidentWithInvalidId(){
        addTestIncident(IncidentType.FIRE.name(), IncidentStatus.RESOLVED.name());
        Incident result = repo.getById(10000);
        assertNull(result);
    }

    @Test
    public void updateFunctions(){
        int id = addTestIncident();
        Incident incident = repo.getById(id);
        incident.setType(IncidentType.FIRE);
        incident.setStatus(IncidentStatus.RESOLVED);
        incident.setDescription("Updated");
        incident.addAssignedResponder(1);
        incident.setLocation("Updated");
        Incident updated = repo.update(incident);

        assertEquals(IncidentType.FIRE, updated.getType());
        assertEquals(IncidentStatus.RESOLVED, updated.getStatus());
        assertEquals("Updated", updated.getDescription());
        assertEquals(1,updated.getAssignedResponders().size());
        assertEquals("Updated", updated.getLocation());

    }

    @Test(expected = IllegalArgumentException.class)
    public void updateWithNullIncidentThrowsException(){
        assertNull(repo.update(null));
    }

    @Test
    public void updateIncidentWithInvalidIdReturnsNull(){
        Incident test = TestIncident.anIncident().withId(-1).build();
        Incident result = repo.update(test);
        assertNull(result);
    }

    //Util functions

    /**
     * Quick way to create a test incident and insert into the test repo.
     *
     */
    private int addTestIncident(){
        ContentValues values = new ContentValues();
        values.put(DbContract.Incidents.TYPE, IncidentType.EMT.name());
        values.put(DbContract.Incidents.STATUS, IncidentStatus.NEW.name());
        values.put(DbContract.Incidents.DESCRIPTION, "Test");
        values.put(DbContract.Incidents.LOCATION, "Test");
        values.put(DbContract.Incidents.PRIORITY, IncidentPriority.LOW.name());
        values.put(DbContract.Incidents.TITLE, "Test");
        return (int)db.insertOrThrow(DbContract.Incidents.TABLE, null,values);
    }

    /**
     * addTestIncident is for inserting an incident into the DB without relying on the repos functions
     * use this to keep tests atomic
     *
     */
    private int addTestIncident(String type, String status){
        ContentValues values = new ContentValues();
        values.put(DbContract.Incidents.TYPE, type);
        values.put(DbContract.Incidents.STATUS, status);
        values.put(DbContract.Incidents.DESCRIPTION, "Test");
        values.put(DbContract.Incidents.LOCATION, "Test");
        values.put(DbContract.Incidents.PRIORITY, IncidentPriority.LOW.name());
        values.put(DbContract.Incidents.TITLE, "Test");
        return (int)db.insertOrThrow(DbContract.Incidents.TABLE, null,values);
    }
}