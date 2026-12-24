package com.prepdeploy.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class AnswerEvaluationItemDto {

    @NotNull(message = "Answer ID is required")
    @Positive(message = "Answer ID must be a positive number")
    private Long answerId;

    @NotNull(message = "Marks awarded is required")
    @DecimalMin(value = "0.00", message = "Marks awarded cannot be negative")
    private BigDecimal marksAwarded;

    @Size(max = 2000, message = "Trainer feedback must not exceed 2000 characters")
    private String trainerFeedback;

    public AnswerEvaluationItemDto() {
    }

    public AnswerEvaluationItemDto(Long answerId, BigDecimal marksAwarded, String trainerFeedback) {
        this.answerId = answerId;
        this.marksAwarded = marksAwarded;
        this.trainerFeedback = trainerFeedback;
    }

    public Long getAnswerId() {
        return answerId;
    }

    public void setAnswerId(Long answerId) {
        this.answerId = answerId;
    }

    public BigDecimal getMarksAwarded() {
        return marksAwarded;
    }

    public void setMarksAwarded(BigDecimal marksAwarded) {
        this.marksAwarded = marksAwarded;
    }

    public String getTrainerFeedback() {
        return trainerFeedback;
    }

    public void setTrainerFeedback(String trainerFeedback) {
        this.trainerFeedback = trainerFeedback;
    }
}
