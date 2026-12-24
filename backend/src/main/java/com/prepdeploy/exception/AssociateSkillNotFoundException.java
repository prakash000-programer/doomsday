package com.prepdeploy.exception;

/**
 * Thrown when an associate technical skill cannot be found.
 */
public class AssociateSkillNotFoundException extends RuntimeException {

    public AssociateSkillNotFoundException(String message) {
        super(message);
    }
}
