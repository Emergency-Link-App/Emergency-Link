package com.example.emergencylink.persistence.interfaces;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.persistence.query.IncidentQuery;


import java.util.ArrayList;
import java.util.List;

public interface IncidentRepository extends Repository<Incident, IncidentQuery>{
    Incident add(Incident incident);
    Incident getById(int id);
    ArrayList<Incident> getAll();
    List<Incident> find(IncidentQuery query);
    void deleteById(int id);
    Incident update(Incident incident);
}
