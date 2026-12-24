package com.prepdeploy.exception;

/** The request clashes with the current state of the data. Returned as 409 Conflict. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
