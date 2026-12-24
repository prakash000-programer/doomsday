package com.prepdeploy.exception;

/**
 * Thrown when attempting to create/update an associate profile with a duplicate userId or email.
 */
public class DuplicateAssociateProfileException extends RuntimeException {

    public DuplicateAssociateProfileException(String message) {
        super(message);
    }
}
