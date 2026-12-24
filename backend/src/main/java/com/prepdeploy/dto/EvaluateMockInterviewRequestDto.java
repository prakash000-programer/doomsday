package com.prepdeploy.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public class EvaluateMockInterviewRequestDto {

    @NotEmpty(message = "Answer evaluations are required")
    @Valid
    private List<AnswerEvaluationItemDto> answerEvaluations;

    @Size(max = 3000, message = "Overall feedback must not exceed 3000 characters")
    private String overallFeedback;

    public EvaluateMockInterviewRequestDto() {
    }

    public EvaluateMockInterviewRequestDto(List<AnswerEvaluationItemDto> answerEvaluations, String overallFeedback) {
        this.answerEvaluations = answerEvaluations;
        this.overallFeedback = overallFeedback;
    }

    public List<AnswerEvaluationItemDto> getAnswerEvaluations() {
        return answerEvaluations;
    }

    public void setAnswerEvaluations(List<AnswerEvaluationItemDto> answerEvaluations) {
        this.answerEvaluations = answerEvaluations;
    }

    public String getOverallFeedback() {
        return overallFeedback;
    }

    public void setOverallFeedback(String overallFeedback) {
        this.overallFeedback = overallFeedback;
    }
}
