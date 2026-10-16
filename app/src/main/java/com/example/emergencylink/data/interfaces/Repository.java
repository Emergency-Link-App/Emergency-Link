package com.example.emergencylink.data.interfaces;
import java.util.Optional;

public interface Repository<T> {
    T add(T object);
    Optional<T> getById(int id);
}
