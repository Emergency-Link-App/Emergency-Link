package com.example.emergencylink.data;
import com.example.emergencylink.objects.Incident;
import java.util.List;

public interface IncidentRepository {
    void add(Incident incident);
    void addAll(List<Incident> incident);
}
