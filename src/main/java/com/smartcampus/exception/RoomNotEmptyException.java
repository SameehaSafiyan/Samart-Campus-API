package com.smartcampus.exception;

//Part 5 - 1) Resource Conflict

public class RoomNotEmptyException extends RuntimeException {

    public RoomNotEmptyException(String message) {
        super(message);
    }
}
