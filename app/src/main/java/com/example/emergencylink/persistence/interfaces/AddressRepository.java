package com.example.emergencylink.persistence.interfaces;

import com.example.emergencylink.objects.Coordinate;

import java.util.ArrayList;
import java.util.List;

public interface AddressRepository {
    void addAll(ArrayList<Coordinate> coordinate);
    Coordinate getByFullAddress(String address);
    List<Coordinate> searchByAddress(String address, long limit);
    int countAll();
}
