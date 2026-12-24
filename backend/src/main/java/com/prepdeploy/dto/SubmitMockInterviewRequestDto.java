package com.prepdeploy.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public class SubmitMockInterviewRequestDto {

    @NotEmpty(message = "At least one answer must be submitted")
    @Valid
    private List<SubmitAnswerItemDto> answers;

    public SubmitMockInterviewRequestDto() {
    }

    public SubmitMockInterviewRequestDto(List<SubmitAnswerItemDto> answers) {
        this.answers = answers;
    }

    public List<SubmitAnswerItemDto> getAnswers() {
        return answers;
    }

    public void setAnswers(List<SubmitAnswerItemDto> answers) {
        this.answers = answers;
    }
}
