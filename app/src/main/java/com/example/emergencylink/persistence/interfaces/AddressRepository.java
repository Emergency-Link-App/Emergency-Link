package com.example.emergencylink.persistence.interfaces;

import com.example.emergencylink.objects.Coordinate;
import java.util.List;

public interface AddressRepository {
    Coordinate getByFullAddress(String address);
    List<Coordinate> searchByAddress(String address, long limit);
}
