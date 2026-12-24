package com.prepdeploy.dto;

import com.prepdeploy.entity.QuestionDifficulty;
import java.time.LocalDateTime;

public class InterviewQuestionResponseDto {

    private Long id;
    private String technology;
    private String topic;
    private QuestionDifficulty difficulty;
    private String questionText;
    private Integer maxMarks;
    private Boolean active;
    private LocalDateTime createdAt;

    public InterviewQuestionResponseDto() {
    }

    public InterviewQuestionResponseDto(Long id,
                                        String technology,
                                        String topic,
                                        QuestionDifficulty difficulty,
                                        String questionText,
                                        Integer maxMarks,
                                        Boolean active,
                                        LocalDateTime createdAt) {
        this.id = id;
        this.technology = technology;
        this.topic = topic;
        this.difficulty = difficulty;
        this.questionText = questionText;
        this.maxMarks = maxMarks;
        this.active = active;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
