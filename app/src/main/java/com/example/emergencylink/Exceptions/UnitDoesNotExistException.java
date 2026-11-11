package com.example.emergencylink.Exceptions;

public class UnitDoesNotExistException extends RuntimeException {
  public UnitDoesNotExistException(int id) {
    super("\"Unit with ID: \" + id +\" does not exist\"");
  }
}
