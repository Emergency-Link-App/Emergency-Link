package com.example.emergencylink.data.interfaces;
import com.example.emergencylink.objects.Incident;
import java.util.Optional;
public interface IncidentRepository extends Repository<Incident>{
    Incident add(Incident incident);

    Optional<Incident> getById(int id);

}
