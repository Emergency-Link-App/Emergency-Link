package com.example.emergencylink.business.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.example.emergencylink.Exceptions.InvalidAddressException;
import com.example.emergencylink.objects.Coordinate;
import com.example.emergencylink.persistence.fake.StubAddressRepository;
import com.example.emergencylink.persistence.interfaces.AddressRepository;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.List;

public class AddressServiceTest {
    private AddressService addressService;
    private AddressService mockAddressService;
    private AddressRepository mockAddressRepository;


    @Before
    public void setUp(){

        mockAddressRepository = mock(AddressRepository.class);
        mockAddressService = new AddressService(mockAddressRepository);
        addressService = new AddressService(new StubAddressRepository());

    }

    @Test()
    public void testAddValidAddress(){
        //49.929527959750914, -97.12010979689381)",163 MCADAM AVE
        double actualLat = 49.929527959750914;
        double actualLong = -97.12010979689381;
        String actualAddress = "163 MCADAM AVE";
        double delta = 0.0; //Delta is 0 because we expect an exact match;
        Coordinate test = new Coordinate(actualLat,
                actualLong,
                actualAddress);
        ArrayList<Coordinate> testList = new ArrayList<>();
        testList.add(test);
        ArgumentCaptor<ArrayList<Coordinate>> captorList = ArgumentCaptor.forClass((Class) ArrayList.class);

        mockAddressService.addAll(testList);
        verify(mockAddressRepository, times(1)).addAll(captorList.capture());
        ArrayList<Coordinate> saved = captorList.getValue();
        assertEquals(1, saved.size());
        assertEquals(actualAddress, saved.get(0).getAddress());
        assertEquals(49.929527959750914,saved.get(0).getLatitude(),delta);
        assertEquals(-97.12010979689381,saved.get(0).getLongitude(),delta);
    }

    @Test(expected= InvalidAddressException.class)
    public void testAddFailsWithInvalidAddress(){
        Coordinate test = new Coordinate(49.929527959750914,
                -97.12010979689381,
                "");
        ArrayList<Coordinate> testList = new ArrayList<>();
        testList.add(test);
        addressService.addAll(testList);
    }

    @Test(expected = InvalidAddressException.class)
    public void testAddFailsWithInvalidLatitude(){
        Coordinate test = new Coordinate(199.929527959750914,
                -97.12010979689381,
                "163 MCADAM AVE");
        ArrayList<Coordinate> testList = new ArrayList<>();
        testList.add(test);
        addressService.addAll(testList);
    }

    @Test(expected = InvalidAddressException.class)
    public void testAddFailsWithInvalidLongitude(){
        Coordinate test = new Coordinate(49.929527959750914,
                397.12010979689381,
                "163 MCADAM AVE");
        ArrayList<Coordinate> testList = new ArrayList<>();
        testList.add(test);
        addressService.addAll(testList);
    }

    @Test()
    public void testFindByAddressReturnsValidAddress(){
        String expected = "4540 PORTAGE AVE";
        Coordinate result = addressService.findByAddress(expected);
        String actual = result.getAddress();
        assertEquals(expected, actual);
    }

    @Test()
    public void testFindByAddressReturnsNullWithNoMatchingAddress(){
        String expected = "6767 MEME ST";
        Coordinate result = addressService.findByAddress(expected);
        assertNull(result);
    }

    @Test()
    public void testCountAllReturnsAmountOfAddresses(){
        assertEquals(8,addressService.countAll());
    }

    @Test()
    public void testSuggestReturnsMatchingAddress(){
        String expected = "POR";
        ArrayList<Coordinate> result = (ArrayList<Coordinate>) addressService.suggest(expected, 7L);

        for (Coordinate coordinate: result) {
            assertTrue(coordinate.getAddress().contains(expected));
        }
    }

    @Test()
    public void testSuggestReturnsNullWithNoMatching(){
        String expected = "REALLY LONG INPUT THAT THERE IS NO WAY THERE IS A MATCHING ADDRESS, TRUST ME BRO";
        ArrayList<Coordinate> result = (ArrayList<Coordinate>) addressService.suggest(expected, 7L);

        assertEquals(0,result.size());
    }

    @Test()
    public void testFindByAddressWithHandlesBlankAndNullStrings(){
        Coordinate nullString = addressService.findByAddress(null);
        Coordinate emptyString = addressService.findByAddress("");
        Coordinate spacesOnlyString = addressService.findByAddress("  ");
        assertNull(nullString);
        assertNull(emptyString);
        assertNull(spacesOnlyString);
    }


}
