package com.prepdeploy.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class StartMockInterviewRequestDto {

    @NotBlank(message = "Technology is required")
    @Size(max = 100, message = "Technology must not exceed 100 characters")
    private String technology;

    @Min(value = 1, message = "Question count must be at least 1")
    @Max(value = 20, message = "Question count must not exceed 20")
    private Integer questionCount = 5;

    public StartMockInterviewRequestDto() {
    }

    public StartMockInterviewRequestDto(String technology, Integer questionCount) {
        this.technology = technology;
        this.questionCount = questionCount != null ? questionCount : 5;
    }

    public String getTechnology() {
        return technology;
    }

    public void setTechnology(String technology) {
        this.technology = technology;
    }

    public Integer getQuestionCount() {
        return questionCount;
    }

    public void setQuestionCount(Integer questionCount) {
        this.questionCount = questionCount;
    }
}
