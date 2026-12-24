package com.prepdeploy.dto;

import com.prepdeploy.entity.AnswerOption;
import com.prepdeploy.entity.DifficultyLevel;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Body for creating or replacing a question. */
public record QuestionRequest(
        @NotNull(message = "Assessment id is required")
        Long assessmentId,

        @NotBlank(message = "Question text is required")
        @Size(max = 2000, message = "Question text can have at most 2000 characters")
        String questionText,

        @NotBlank(message = "Technology is required")
        @Size(max = 100, message = "Technology can have at most 100 characters")
        String technology,

        @NotBlank(message = "Topic is required")
        @Size(max = 100, message = "Topic can have at most 100 characters")
        String topic,

        @NotBlank(message = "Option A is required")
        @Size(max = 500, message = "Option A can have at most 500 characters")
        String optionA,

        @NotBlank(message = "Option B is required")
        @Size(max = 500, message = "Option B can have at most 500 characters")
        String optionB,

        @NotBlank(message = "Option C is required")
        @Size(max = 500, message = "Option C can have at most 500 characters")
        String optionC,

        @NotBlank(message = "Option D is required")
        @Size(max = 500, message = "Option D can have at most 500 characters")
        String optionD,

        @NotNull(message = "Correct answer is required")
        AnswerOption correctAnswer,

        @NotNull(message = "Difficulty level is required")
        DifficultyLevel difficultyLevel,

        @NotNull(message = "Marks are required")
        @Min(value = 1, message = "Marks must be at least 1")
        @Max(value = 100, message = "Marks can be at most 100")
        Integer marks) {
}
