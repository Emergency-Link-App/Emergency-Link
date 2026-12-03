package com.example.emergencylink.presentation.components;

import com.example.emergencylink.objects.Unit;

/** One entry of the unit dropdown on the incident form. */
public class UnitOption {
    private final Unit unit;
    private final String label;

    public UnitOption(Unit unit) {
        this.unit = unit;
        int members = unit.getAssignedResponders().size();
        this.label = unit.getUnitName() + " (" + members + (members == 1 ? " responder)" : " responders)");
    }

    /** The "Select..." entry, which has no unit. */
    public UnitOption(String label) {
        this.unit = null;
        this.label = label;
    }

    /** @return the unit, or null for the "Select..." entry */
    public Unit getUnit() { return unit; }

    @Override
    public String toString() { return label; }
}