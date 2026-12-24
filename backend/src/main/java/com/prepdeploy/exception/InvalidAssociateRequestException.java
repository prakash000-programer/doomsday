package com.prepdeploy.exception;

/**
 * Thrown when an associate request violates business rules (e.g., no client account selected
 * for skill analysis, or referenced client account does not exist).
 */
public class InvalidAssociateRequestException extends RuntimeException {

    public InvalidAssociateRequestException(String message) {
        super(message);
    }
}
