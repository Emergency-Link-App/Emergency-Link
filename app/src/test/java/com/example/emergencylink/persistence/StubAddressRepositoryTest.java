package com.example.emergencylink.persistence;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import com.example.emergencylink.objects.Coordinate;
import com.example.emergencylink.persistence.fake.StubAddressRepository;

import org.junit.Test;

public class StubAddressRepositoryTest {
    @Test
    public void getByFullAddressFindsKnownAddressIgnoringCase(){
        StubAddressRepository repo = new StubAddressRepository();
        Coordinate c = repo.getByFullAddress("300 portage ave");
        assertNotNull(c);
        assertEquals("300 PORTAGE AVE", c.getAddress());
    }

    @Test
    public void getByFullAddressReturnsNullForUnknownAddress(){
        StubAddressRepository repo = new StubAddressRepository();
        assertNull(repo.getByFullAddress("1 NOWHERE ST"));
    }
}
