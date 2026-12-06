package com.example.emergencylink.business.util;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.objects.User;

import org.junit.Before;
import org.junit.Test;

public class UnitAvailabilityTest {
    private UserService userService;

    @Before
    public void setUp() {
        userService = mock(UserService.class);
    }

    private Unit unitOf(int... memberIds) {
        Unit unit = new Unit(1, "Engine 1", IncidentType.FIRE, "Station", CallStatus.Available);
        for (int id : memberIds) unit.addAssignedResponder(id);
        return unit;
    }

    private void member(int id, CallStatus status) {
        when(userService.getById(id)).thenReturn(
                User.FirstResponder("F" + id, "L", "user" + id, status, IncidentType.FIRE));
    }

    @Test
    public void unitWithoutRespondersHasNoRespondersAndIsNotAvailable() {
        assertFalse(UnitAvailability.hasResponders(unitOf()));
        assertFalse(UnitAvailability.isAvailable(unitOf(), userService));
    }

    @Test
    public void unitWithAllMembersAvailableIsAvailable() {
        member(1, CallStatus.Available);
        member(2, CallStatus.Available);
        assertTrue(UnitAvailability.isAvailable(unitOf(1, 2), userService));
    }

    @Test
    public void oneRespondingMemberMakesTheUnitUnavailable() {
        member(1, CallStatus.Available);
        member(2, CallStatus.Responding);
        assertFalse(UnitAvailability.isAvailable(unitOf(1, 2), userService));
    }

    @Test
    public void oneUnavailableMemberMakesTheUnitUnavailable() {
        member(1, CallStatus.Unavailable);
        assertFalse(UnitAvailability.isAvailable(unitOf(1), userService));
    }

    @Test
    public void aMemberWhoDoesNotExistMakesTheUnitUnavailable() {
        when(userService.getById(1)).thenReturn(null);
        assertFalse(UnitAvailability.isAvailable(unitOf(1), userService));
    }

    @Test
    public void aMemberWhoIsNotAFirstResponderMakesTheUnitUnavailable() {
        when(userService.getById(1)).thenReturn(User.Dispatcher("Peggy", "Hill", "phill"));
        assertFalse(UnitAvailability.isAvailable(unitOf(1), userService));
    }
}