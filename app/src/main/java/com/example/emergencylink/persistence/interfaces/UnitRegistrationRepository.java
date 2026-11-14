package com.example.emergencylink.persistence.interfaces;

import com.example.emergencylink.objects.Unit;
import java.util.ArrayList;

public interface UnitRegistrationRepository extends Repository<Unit>{
    Unit add(Unit unit);
    Unit getById(int id);
    ArrayList<Unit> getAll();
    Unit update(Unit unit);
}
