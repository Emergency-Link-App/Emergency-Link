package com.example.emergencylink.presentation.viewModels;

import com.example.emergencylink.objects.Unit;

public class UnitCreationResult {
    private final Unit unit;
    private final String errorMessage;

    private UnitCreationResult(
            Unit unit, String errorMessage) {
        this.unit = unit;
        this.errorMessage = errorMessage;
    }

    public static UnitCreationResult success(Unit unit) {
        return new UnitCreationResult(unit, null);
    }

    public static UnitCreationResult failure(String errorMessage) {
        return new UnitCreationResult(null, errorMessage);
    }

    public boolean isSuccessful() {
        return unit != null;
    }

    public Unit getUnit() {
        return unit;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
