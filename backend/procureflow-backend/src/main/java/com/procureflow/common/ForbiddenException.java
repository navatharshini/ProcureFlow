package com.procureflow.common;

/** Thrown when a logged-in user is not allowed to do this action. The API returns 403. */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}