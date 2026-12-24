package com.prepdeploy.dto.associate;

import java.time.Instant;

/**
 * Standard JSON envelope returned by Member 2 endpoints.
 * Aligned with the shared REST response convention documented in
 * docs/MEMBER2_ASSOCIATE_PROFILE_INTEGRATION.md.
 *
 * @param <T> payload type
 */
public class AssociateApiResponse<T> {

    private boolean success;
    private String message;
    private T data;
    private Instant timestamp;

    public AssociateApiResponse() {
    }

    public AssociateApiResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.timestamp = Instant.now();
    }

    public static <T> AssociateApiResponse<T> ok(String message, T data) {
        return new AssociateApiResponse<>(true, message, data);
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}
