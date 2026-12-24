package com.prepdeploy.dto;

import com.prepdeploy.entity.QuestionDifficulty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class InterviewQuestionRequestDto {

    @NotBlank(message = "Technology is required")
    @Size(max = 100, message = "Technology must not exceed 100 characters")
    private String technology;

    @NotBlank(message = "Topic is required")
    @Size(max = 100, message = "Topic must not exceed 100 characters")
    private String topic;

    @NotNull(message = "Difficulty is required")
    private QuestionDifficulty difficulty;

    @NotBlank(message = "Question text is required")
    @Size(max = 2000, message = "Question text must not exceed 2000 characters")
    private String questionText;

    @NotNull(message = "Maximum marks is required")
    @Min(value = 1, message = "Maximum marks must be at least 1")
    @Max(value = 100, message = "Maximum marks must not exceed 100")
    private Integer maxMarks;

    private Boolean active = Boolean.TRUE;

    public InterviewQuestionRequestDto() {
    }

    public InterviewQuestionRequestDto(String technology,
                                       String topic,
                                       QuestionDifficulty difficulty,
                                       String questionText,
                                       Integer maxMarks,
                                       Boolean active) {
        this.technology = technology;
        this.topic = topic;
        this.difficulty = difficulty;
        this.questionText = questionText;
        this.maxMarks = maxMarks;
        this.active = active;
    }

    public String getTechnology() {
        return technology;
    }

    public void setTechnology(String technology) {
        this.technology = technology;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public QuestionDifficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(QuestionDifficulty difficulty) {
        this.difficulty = difficulty;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public Integer getMaxMarks() {
        return maxMarks;
    }

    public void setMaxMarks(Integer maxMarks) {
        this.maxMarks = maxMarks;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
