package com.smartcampus.exception;


//Part 5 - 2) State Constraint

public class SensorUnavailableException extends RuntimeException {

    public SensorUnavailableException(String message) {
        super(message);
    }
}
