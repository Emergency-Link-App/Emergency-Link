package com.example.emergencylink.persistence.real;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.core.app.ApplicationProvider;

import com.example.emergencylink.business.util.FakeHasher;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.persistence.fake.StubCredentialRepository;
import com.example.emergencylink.persistence.query.UserQuery;
import com.example.emergencylink.persistence.seeders.UserDemoDataSeeder;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;


public class SQLUserRepositoryTest {
    private static final String TEST_DB = "";
    private SQLUserRepository repo;
    private AppDatabaseHelper dbHelper;
    private Context context;
    private SQLiteDatabase db;
    private UserDemoDataSeeder seeder;

    @Before
    public void setUp(){
        context = ApplicationProvider.getApplicationContext();
        dbHelper = new AppDatabaseHelper(context, null);
        db = dbHelper.getWritableDatabase();
        repo = new SQLUserRepository(dbHelper);

        //Using fake hasher and stub creds repo here because we don't need them for this test.
        seeder = new UserDemoDataSeeder(repo, new FakeHasher(),new StubCredentialRepository());

        seeder.seedIfEmpty();
    }

    @After
    public void tearDown(){
        dbHelper.close();
        context.deleteDatabase(null);
    }
    @Test
    public void testAddUserWorks(){
        repo.add(User.Dispatcher("Tim", "Allen","TimTheToolman"));
        repo.add(User.FirstResponder("James","McGill","SaulGoodman", CallStatus.Available, IncidentType.FIRE));
        repo.add(User.Dispatcher("Walter","White","Heisenberg"));
    }

    @Test
    public void testGetByIdPasses(){
        User first = repo.add(User.Dispatcher("Mace","Windu","PurpleSaber"));
        User result = repo.getById(first.getId());

        assertEquals("Mace Windu",result.getFullName());
    }

    @Test
    public void testFindFunctionsWithAllFields(){
        String expected = "test";
        UserQuery query = UserQuery.builder().userName(expected).build();
        User result = repo.find(query).getFirst();
        assertNotNull(result);
        assertEquals(expected,result.getUserName());

        query = UserQuery.builder().firstName("Pan").build();
        result = repo.find(query).getFirst();
        assertNotNull(result);
        assertEquals("Pan",result.getFirstName());



    }
}
