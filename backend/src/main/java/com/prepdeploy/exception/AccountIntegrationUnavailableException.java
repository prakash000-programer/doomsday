package com.prepdeploy.exception;

/**
 * Thrown when Member 1's Client Account provider bean has not yet been wired
 * into the Spring context. Prevents silent mock fallbacks in runtime environments.
 */
public class AccountIntegrationUnavailableException extends RuntimeException {

    public AccountIntegrationUnavailableException(String message) {
        super(message);
    }
}
