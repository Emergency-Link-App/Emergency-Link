package com.example.emergencylink.persistence.interfaces;
import java.util.ArrayList;
public interface Repository<T> {
    T add(T object);
    T getById(int id);
    ArrayList<T> getAll();
    T update(T object);
}
