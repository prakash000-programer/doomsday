package com.prepdeploy.dto;

import com.prepdeploy.entity.AnswerOption;
import jakarta.validation.constraints.NotNull;

/** One selected answer. Leave unanswered questions out of the list. */
public record AnswerRequest(
        @NotNull(message = "Question id is required")
        Long questionId,

        @NotNull(message = "Selected answer is required")
        AnswerOption selectedAnswer) {
}
