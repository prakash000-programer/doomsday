package com.prepdeploy.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * An empty answers list is allowed and scores 0 (for example when time runs out).
 * A missing answers field is rejected, because that is a client mistake.
 */
public record SubmitAssessmentRequest(
        @NotNull(message = "Associate id is required")
        Long associateId,

        @NotNull(message = "Answers are required. Send an empty list if nothing was answered")
        List<@NotNull(message = "An answer cannot be null") @Valid AnswerRequest> answers) {
}
