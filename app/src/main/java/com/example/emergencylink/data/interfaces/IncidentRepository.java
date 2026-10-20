package com.example.emergencylink.data.interfaces;
import com.example.emergencylink.objects.Incident;

import java.util.ArrayList;
public interface IncidentRepository extends Repository<Incident> {
    Incident add(Incident incident);

    Incident getById(int id);

    ArrayList<Incident> getAll();

    void deleteById(int id);

    Incident update(Incident incident);
}
