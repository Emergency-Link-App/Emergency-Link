package com.example.emergencylink.persistence.real;

import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.provider.ContactsContract;

import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.test.core.app.ApplicationProvider;

import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.Unit;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

//Simple tests just to make sure this works.
public class SQLUnitRegistrationRepositoryTest {
    //Leave test DB_Null to get in-memory database.
    private static final String TEST_DB=null;
    private SQLUnitRegistrationRepository repo;
    private SupportSQLiteDatabase db;

    @Before
    public void setUp(){
        Context context = ApplicationProvider.getApplicationContext();
        AppDatabaseHelper dbHelper = new AppDatabaseHelper(context, TEST_DB);
        db = dbHelper.getWritableDatabase();
        repo = new SQLUnitRegistrationRepository(dbHelper);
    }

    @Test
    public void testAddWorksAndReturnsAnID(){
        Unit test = new Unit(0, "test", IncidentType.FIRE,"Here", CallStatus.Available);
        Unit result = repo.add(test);

        assertTrue(result.getId() >0);
    }

    @Test
    public void testAddWithMultipleReturnsDifferentIDs(){
        Unit test = new Unit(0, "test", IncidentType.FIRE,"Here", CallStatus.Available);
        Unit test2 = new Unit(0, "test", IncidentType.FIRE,"Here", CallStatus.Available);
        Unit result = repo.add(test);
        Unit result2 = repo.add(test2);
        assertNotEquals(result.getId(), result2.getId());
    }
}
