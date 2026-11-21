package com.example.emergencylink.presentation.viewModels;

import com.example.emergencylink.objects.Unit;

public class UnitListItems {
    private final Unit unit;
    private final String responderNames;

    public UnitListItems(
            Unit unit,
            String responderNames) {
        this.unit = unit;
        this.responderNames = responderNames;
    }

    public Unit getUnit() {
        return unit;
    }

    public String getResponderNames() {
        return responderNames;
    }
}
