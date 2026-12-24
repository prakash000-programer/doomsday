package com.prepdeploy.exception;

/**
 * Thrown when attempting to add or rename a skill that already exists for the associate.
 */
public class DuplicateAssociateSkillException extends RuntimeException {

    public DuplicateAssociateSkillException(String message) {
        super(message);
    }
}
