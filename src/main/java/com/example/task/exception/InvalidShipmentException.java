package com.example.task.exception;

public class InvalidShipmentException extends RuntimeException {

    public InvalidShipmentException(String message) {
        super(message);
    }
}
