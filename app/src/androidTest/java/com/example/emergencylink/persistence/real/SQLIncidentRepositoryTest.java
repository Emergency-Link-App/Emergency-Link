package com.example.emergencylink.persistence.real;
import android.content.Context;
import androidx.test.platform.app.InstrumentationRegistry;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;

import org.junit.Before;
import org.junit.Test;

public class SQLIncidentRepositoryTest{
    private SQLIncidentRepository repo;
    @Before
    public void setUp(){
        Context context = InstrumentationRegistry.getInstrumentation().getContext();
        repo = new SQLIncidentRepository(context);

    }

    @Test
    public void testAddIncidentSetsId(){
        Incident test = new Incident(
                0, "Original", "Original description", "Original location",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW);
        Incident result = repo.add(test);
        assertNotEquals(test.getId(),result.getId());
        assertTrue(result.getId()>0);
    }

    @Test
    public void testAddIncidentReturnsOriginalItem(){
        Incident original = new Incident(
                0, "Original", "Original description", "Original location",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW);
        Incident result = repo.add(original);

        assertEquals(original.getTitle(), result.getTitle());
        assertEquals(original.getLocation(), result.getLocation());
        assertEquals(original.getPriority(), result.getPriority());
        assertEquals(original.getDescription(), result.getDescription());
        assertEquals(original.getType(), result.getType());
    }

    @Test
    public void testAddIncidentWithRespondersPasses(){
        Incident original = new Incident(
                0, "Original", "Original description", "Original location",
                IncidentStatus.NEW, IncidentType.EMT, IncidentPriority.LOW);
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

}