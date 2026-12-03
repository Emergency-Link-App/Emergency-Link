package com.example.emergencylink.persistence.real;
import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.test.core.app.ApplicationProvider;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.persistence.query.IncidentQuery;
import com.example.emergencylink.persistence.testutil.TestIncident;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class SQLIncidentRepositoryTest{
    private static final String TEST_DB = DbContract.TEST_DB_NAME;
    private SQLIncidentRepository repo;
    private AppDatabaseHelper dbHelper;
    private Context context;
    private SupportSQLiteDatabase db;

    @Before
    public void setUp(){
        context = ApplicationProvider.getApplicationContext();
        dbHelper = new AppDatabaseHelper(context, TEST_DB);
        db = dbHelper.getWritableDatabase();
        repo = new SQLIncidentRepository(dbHelper);
    }
    @After
    public void tearDown(){
        dbHelper.close();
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
    public void testAddIncidentWithUnitIsSaved(){
        int unitId = addTestUnit();
        Incident original = TestIncident.anIncident().withAssignedUnit(unitId).build();

        Incident result = repo.add(original);

        assertNotNull(result);
        assertEquals(unitId, repo.getById(result.getId()).getAssignedUnitId());
    }

    @Test
    public void testAddIncidentWithoutUnitStoresNoUnit(){
        Incident result = repo.add(TestIncident.anIncident().build());

        assertEquals(Incident.NO_UNIT, repo.getById(result.getId()).getAssignedUnitId());
    }

    @Test
    public void testAddIncidentWithUnknownUnitReturnsNull(){
        Incident original = TestIncident.anIncident().withAssignedUnit(9999).build();

        assertNull(repo.add(original));
        assertTrue(repo.getAll().isEmpty());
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
        int unitId = addTestUnit();
        Incident incident = repo.getById(id);
        incident.setType(IncidentType.FIRE);
        incident.setStatus(IncidentStatus.RESOLVED);
        incident.setDescription("Updated");
        incident.setAssignedUnitId(unitId);
        incident.setLocation("Updated");
        Incident updated = repo.update(incident);

        assertEquals(IncidentType.FIRE, updated.getType());
        assertEquals(IncidentStatus.RESOLVED, updated.getStatus());
        assertEquals("Updated", updated.getDescription());
        assertEquals(unitId, updated.getAssignedUnitId());
        assertEquals("Updated", updated.getLocation());

        // and it really reached the database
        assertEquals(unitId, repo.getById(id).getAssignedUnitId());
    }

    @Test
    public void updateCanRemoveTheUnit(){
        int unitId = addTestUnit();
        Incident saved = repo.add(TestIncident.anIncident().withAssignedUnit(unitId).build());

        saved.setAssignedUnitId(Incident.NO_UNIT);
        repo.update(saved);

        assertEquals(Incident.NO_UNIT, repo.getById(saved.getId()).getAssignedUnitId());
    }

    @Test
    public void updateWithUnknownUnitReturnsNull(){
        Incident saved = repo.add(TestIncident.anIncident().build());

        saved.setAssignedUnitId(9999);

        assertNull(repo.update(saved));
        assertEquals(Incident.NO_UNIT, repo.getById(saved.getId()).getAssignedUnitId());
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

    @Test
    public void findByAssignedUnitReturnsOnlyThatUnitsIncidents(){
        int unitA = addTestUnit();
        int unitB = addTestUnit();
        Incident onA = repo.add(TestIncident.anIncident().withAssignedUnit(unitA).build());
        repo.add(TestIncident.anIncident().withAssignedUnit(unitB).build());
        repo.add(TestIncident.anIncident().build());

        List<Incident> found = repo.find(
                IncidentQuery.BuilderFactory().withAssignedUnit(unitA).build());

        assertEquals(1, found.size());
        assertEquals(onA.getId(), found.get(0).getId());
    }

    @Test
    public void findWithNoUnitFilterReturnsEveryIncident(){
        int unitId = addTestUnit();
        repo.add(TestIncident.anIncident().withAssignedUnit(unitId).build());
        repo.add(TestIncident.anIncident().build());

        List<Incident> found = repo.find(IncidentQuery.BuilderFactory().build());

        assertEquals(2, found.size());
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
        return (int)db.insert(DbContract.Incidents.TABLE, SQLiteDatabase.CONFLICT_ABORT,values);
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
        return (int)db.insert(DbContract.Incidents.TABLE, SQLiteDatabase.CONFLICT_ABORT,values);
    }

    /**
     * Inserts a unit row directly (not through the unit repository) so incidents can point at
     * a real unit, because incidents.unitId is a foreign key.
     *
     * @return the id of the inserted unit
     */
    private int addTestUnit(){
        ContentValues values = new ContentValues();
        values.put(DbContract.Unit.UNIT_NAME, "Test Unit");
        values.put(DbContract.Unit.UNIT_TYPE, IncidentType.FIRE.name());
        values.put(DbContract.Unit.ASSIGNED_LOCATION, "Test");
        return (int)db.insert(DbContract.Unit.TABLE, SQLiteDatabase.CONFLICT_ABORT, values);
    }
}