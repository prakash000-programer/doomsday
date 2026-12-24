package com.prepdeploy.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateAssessmentRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 150, message = "Title can have at most 150 characters")
        String title,

        @Size(max = 500, message = "Description can have at most 500 characters")
        String description,

        @NotNull(message = "Duration is required")
        @Min(value = 1, message = "Duration must be at least 1 minute")
        @Max(value = 300, message = "Duration can be at most 300 minutes")
        Integer durationMinutes) {
}
