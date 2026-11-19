package com.example.emergencylink.persistence.interfaces;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.persistence.query.IncidentQuery;

import java.util.ArrayList;
import java.util.List;

public interface IncidentRepository extends Repository<Incident>, Queryable<Incident, IncidentQuery> {
    Incident add(Incident incident);
    Incident getById(int id);
    ArrayList<Incident> getAll();
    List<Incident> find(IncidentQuery query);
    List<Incident> findByUserID(int id, Integer limit);
    Incident update(Incident incident);
    boolean delete(int id);   // true if a row was deleted
}
