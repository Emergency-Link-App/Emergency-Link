package com.example.emergencylink.business.util;

import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;

/** Decides whether a unit can be sent to an incident. */
public final class UnitAvailability {
    private UnitAvailability() {}

    /**
     * A unit can only be assigned if it has first responders.
     * @param unit the unit to check
     * @return true if at least one first responder is assigned to the unit
     */
    public static boolean hasResponders(Unit unit) {
        return !unit.getAssignedResponders().isEmpty();
    }

    /**
     * A unit is available when it has at least one member and every member is a first
     * responder whose call status is Available.
     * @param unit the unit to check
     * @param userService used to look up each member's current status
     * @return true if the unit can be assigned to an incident right now
     */
    public static boolean isAvailable(Unit unit, UserService userService) {
        if (!hasResponders(unit)) return false;
        for (int responderId : unit.getAssignedResponders()) {
            User member = userService.getById(responderId);
            if (member == null
                    || member.getUserType() != UserType.FirstResponder
                    || member.getCallStatus() != CallStatus.Available) {
                return false;
            }
        }
        return true;
    }
}