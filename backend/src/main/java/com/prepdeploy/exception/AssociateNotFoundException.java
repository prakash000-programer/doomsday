package com.prepdeploy.exception;

/**
 * Thrown when an associate profile cannot be found.
 */
public class AssociateNotFoundException extends RuntimeException {

    public AssociateNotFoundException(String message) {
        super(message);
    }
}
