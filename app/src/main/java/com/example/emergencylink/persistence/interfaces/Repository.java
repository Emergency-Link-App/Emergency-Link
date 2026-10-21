package com.example.emergencylink.persistence.interfaces;
import java.util.List;
import java.util.ArrayList;
public interface Repository<T,Q> {
    T add(T object);
    T getById(int id);
    ArrayList<T> getAll();
    void deleteById(int id);
    T update(T object);
    List<T> find(Q query);
}
