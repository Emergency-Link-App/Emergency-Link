package com.example.emergencylink.persistence.interfaces;
import java.util.List;
import java.util.ArrayList;
public interface Repository<T> {
    T add(T object);
    T getById(int id);
    ArrayList<T> getAll();
    void deleteById(int id);
    T update(T object);
}
