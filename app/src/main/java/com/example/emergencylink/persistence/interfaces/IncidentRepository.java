package com.example.emergencylink.persistence.interfaces;
import com.example.emergencylink.objects.Incident;


import java.util.ArrayList;
import java.util.List;

public interface IncidentRepository extends Repository<Incident>{
    Incident add(Incident incident);
    Incident getById(int id);
    ArrayList<Incident> getAll();
    void deleteById(int id);
    Incident update(Incident incident);
}
