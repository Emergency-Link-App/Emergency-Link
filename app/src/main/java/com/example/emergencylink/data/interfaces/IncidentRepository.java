package com.example.emergencylink.data.interfaces;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;

import java.util.ArrayList;
public interface IncidentRepository extends Repository<Incident>{
    Incident add(Incident incident);
    Incident getById(int id);
    ArrayList<Incident> getAll();
    void deleteById(int id);
    Incident updatePriority(int id, IncidentPriority priority);
    Incident updateStatus(int id, IncidentStatus status);
}
