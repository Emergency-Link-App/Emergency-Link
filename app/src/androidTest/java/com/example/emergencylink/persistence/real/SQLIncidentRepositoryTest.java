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

import com.example.emergencylink.objects.CallStatus;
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
import java.util.Arrays;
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
    public void testAddIncidentWithSeveralUnitsIsSaved(){
        int unitA = addTestUnit();
        int unitB = addTestUnit();

        Incident result = repo.add(TestIncident.anIncident().withAssignedUnits(unitA, unitB).build());

        assertEquals(Arrays.asList(unitA, unitB), repo.getById(result.getId()).getAssignedUnits());
    }

    @Test
    public void testAddIncidentWithoutUnitsStoresNone(){
        Incident result = repo.add(TestIncident.anIncident().build());

        assertTrue(repo.getById(result.getId()).getAssignedUnits().isEmpty());
    }
    @Test
    public void testAddIncidentWithUnknownUnitReturnsNullAndSavesNothing(){
        int unitA = addTestUnit();

        assertNull(repo.add(TestIncident.anIncident().withAssignedUnits(unitA, 9999).build()));
        assertTrue(repo.getAll().isEmpty());   // the incident row was rolled back too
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
    public void testGetAllIncludesEachIncidentsUnits(){
        int unitA = addTestUnit();
        int unitB = addTestUnit();
        Incident one = repo.add(TestIncident.anIncident().withAssignedUnits(unitA, unitB).build());
        Incident two = repo.add(TestIncident.anIncident().build());

        for (Incident incident : repo.getAll()) {
            if (incident.getId() == one.getId()) assertEquals(Arrays.asList(unitA, unitB), incident.getAssignedUnits());
            if (incident.getId() == two.getId()) assertTrue(incident.getAssignedUnits().isEmpty());
        }
    }

    @Test
    public void updateFunctions(){
        int id = addTestIncident();
        int unitId = addTestUnit();
        Incident incident = repo.getById(id);
        incident.setType(IncidentType.FIRE);
        incident.setStatus(IncidentStatus.RESOLVED);
        incident.setDescription("Updated");
        incident.addAssignedUnit(unitId);
        incident.setLocation("Updated");
        Incident updated = repo.update(incident);

        assertEquals(IncidentType.FIRE, updated.getType());
        assertEquals(IncidentStatus.RESOLVED, updated.getStatus());
        assertEquals("Updated", updated.getDescription());
        assertEquals("Updated", updated.getLocation());
        assertEquals(Arrays.asList(unitId), repo.getById(id).getAssignedUnits());
    }
    @Test
    public void updateReplacesTheUnits(){
        int unitA = addTestUnit();
        int unitB = addTestUnit();
        int unitC = addTestUnit();
        Incident saved = repo.add(TestIncident.anIncident().withAssignedUnits(unitA).build());

        saved.replaceAssignedUnits(Arrays.asList(unitB, unitC));
        repo.update(saved);

        assertEquals(Arrays.asList(unitB, unitC), repo.getById(saved.getId()).getAssignedUnits());
    }


    @Test
    public void updateCanRemoveAllUnits(){
        int unitId = addTestUnit();
        Incident saved = repo.add(TestIncident.anIncident().withAssignedUnits(unitId).build());

        saved.replaceAssignedUnits(null);
        repo.update(saved);

        assertTrue(repo.getById(saved.getId()).getAssignedUnits().isEmpty());
    }

    @Test
    public void updateWithUnknownUnitReturnsNullAndKeepsOldUnits(){
        int unitId = addTestUnit();
        Incident saved = repo.add(TestIncident.anIncident().withAssignedUnits(unitId).build());

        saved.addAssignedUnit(9999);

        assertNull(repo.update(saved));
        assertEquals(Arrays.asList(unitId), repo.getById(saved.getId()).getAssignedUnits());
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
    public void findWithNoUnitFilterReturnsEveryIncident(){
        int unitId = addTestUnit();
        repo.add(TestIncident.anIncident().withAssignedUnits(unitId).build());
        repo.add(TestIncident.anIncident().build());

        List<Incident> found = repo.find(IncidentQuery.BuilderFactory().build());

        assertEquals(2, found.size());
    }
    @Test
    public void findByAssignedUnitReturnsEveryIncidentThatIncludesIt(){
        int unitA = addTestUnit();
        int unitB = addTestUnit();
        Incident onlyA = repo.add(TestIncident.anIncident().withAssignedUnits(unitA).build());
        Incident both = repo.add(TestIncident.anIncident().withAssignedUnits(unitA, unitB).build());
        repo.add(TestIncident.anIncident().withAssignedUnits(unitB).build());
        repo.add(TestIncident.anIncident().build());

        List<Incident> found = repo.find(IncidentQuery.BuilderFactory().withAssignedUnit(unitA).build());

        assertEquals(2, found.size());
        List<Integer> ids = new ArrayList<>();
        for (Incident incident : found) ids.add(incident.getId());
        assertTrue(ids.contains(onlyA.getId()));
        assertTrue(ids.contains(both.getId()));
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
        values.put(DbContract.Unit.CALL_STATUS, CallStatus.Available.name());
        return (int)db.insert(DbContract.Unit.TABLE, SQLiteDatabase.CONFLICT_ABORT, values);
    }
}