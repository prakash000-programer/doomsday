package com.prepdeploy.dto;

import com.prepdeploy.entity.QuestionDifficulty;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class MockInterviewAnswerDto {

    private Long answerId;
    private Long questionId;
    private String topic;
    private QuestionDifficulty difficulty;
    private String questionText;
    private Integer maxMarks;
    private String answerText;
    private BigDecimal marksAwarded;
    private String trainerFeedback;
    private LocalDateTime submittedAt;
    private LocalDateTime evaluatedAt;

    public MockInterviewAnswerDto() {
    }

    public MockInterviewAnswerDto(Long answerId,
                                  Long questionId,
                                  String topic,
                                  QuestionDifficulty difficulty,
                                  String questionText,
                                  Integer maxMarks,
                                  String answerText,
                                  BigDecimal marksAwarded,
                                  String trainerFeedback,
                                  LocalDateTime submittedAt,
                                  LocalDateTime evaluatedAt) {
        this.answerId = answerId;
        this.questionId = questionId;
        this.topic = topic;
        this.difficulty = difficulty;
        this.questionText = questionText;
        this.maxMarks = maxMarks;
        this.answerText = answerText;
        this.marksAwarded = marksAwarded;
        this.trainerFeedback = trainerFeedback;
        this.submittedAt = submittedAt;
        this.evaluatedAt = evaluatedAt;
    }

    public Long getAnswerId() {
        return answerId;
    }

    public void setAnswerId(Long answerId) {
        this.answerId = answerId;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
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

    public String getAnswerText() {
        return answerText;
    }

    public void setAnswerText(String answerText) {
        this.answerText = answerText;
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

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public LocalDateTime getEvaluatedAt() {
        return evaluatedAt;
    }

    public void setEvaluatedAt(LocalDateTime evaluatedAt) {
        this.evaluatedAt = evaluatedAt;
    }
}
