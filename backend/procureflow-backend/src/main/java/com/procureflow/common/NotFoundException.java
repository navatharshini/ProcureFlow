package com.procureflow.common;

/** Thrown when a requested item does not exist. The API turns it into 404. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}