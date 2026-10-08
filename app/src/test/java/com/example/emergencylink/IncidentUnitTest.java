package com.example.emergencylink;
import static org.junit.Assert.assertEquals;

import com.example.emergencylink.Exceptions.IncorrectDescription;

import org.junit.Test;
public class IncidentUnitTest {
    //Success case or general case
    @Test
    public void testValidIncident() throws IncorrectDescription {
        Incident incident = new Incident( 1,
                "Fire",
                "Building fire reported",
                "123 Main Street",
                "Open" );
        assertEquals(1, incident.getId());

        assertEquals("Fire", incident.getTitle());
        assertEquals("Building fire reported", incident.getDescription());
        assertEquals("123 Main Street", incident.getLocation());
        assertEquals("Open", incident.getStatus());
    }

    //Failure case or edge case
    @Test (expected = IncorrectDescription.class)
    public void testEmptyDescription() throws IncorrectDescription {
        new Incident( 1, "Fire", "", "123 Main Street", "Open" );
    }

    //Testing for null description, failure case or edge case
    @Test (expected = IncorrectDescription.class)
    public void testNullDescription() throws IncorrectDescription {
        new Incident( 1,
                "Fire",
                null,
                "123 Main Street",
                "Open" );
    }

}
