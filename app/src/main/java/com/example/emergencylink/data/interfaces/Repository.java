package com.example.emergencylink.data.interfaces;
import java.util.Optional;
import java.util.ArrayList;
public interface Repository<T> {
    T add(T object);
    T getById(int id);
    ArrayList<T> getAll();
    void deleteById(int id);
}
