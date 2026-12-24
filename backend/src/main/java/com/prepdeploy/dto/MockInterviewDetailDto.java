package com.prepdeploy.dto;

import com.prepdeploy.entity.InterviewStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class MockInterviewDetailDto {

    private Long id;
    private Long associateId;
    private Long trainerId;
    private String technology;
    private InterviewStatus status;
    private BigDecimal obtainedMarks;
    private BigDecimal maximumMarks;
    private BigDecimal totalScore;
    private String overallFeedback;
    private LocalDateTime startedAt;
    private LocalDateTime submittedAt;
    private LocalDateTime evaluatedAt;
    private List<MockInterviewAnswerDto> answers;

    public MockInterviewDetailDto() {
    }

    public MockInterviewDetailDto(Long id,
                                  Long associateId,
                                  Long trainerId,
                                  String technology,
                                  InterviewStatus status,
                                  BigDecimal obtainedMarks,
                                  BigDecimal maximumMarks,
                                  BigDecimal totalScore,
                                  String overallFeedback,
                                  LocalDateTime startedAt,
                                  LocalDateTime submittedAt,
                                  LocalDateTime evaluatedAt,
                                  List<MockInterviewAnswerDto> answers) {
        this.id = id;
        this.associateId = associateId;
        this.trainerId = trainerId;
        this.technology = technology;
        this.status = status;
        this.obtainedMarks = obtainedMarks;
        this.maximumMarks = maximumMarks;
        this.totalScore = totalScore;
        this.overallFeedback = overallFeedback;
        this.startedAt = startedAt;
        this.submittedAt = submittedAt;
        this.evaluatedAt = evaluatedAt;
        this.answers = answers;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAssociateId() {
        return associateId;
    }

    public void setAssociateId(Long associateId) {
        this.associateId = associateId;
    }

    public Long getTrainerId() {
        return trainerId;
    }

    public void setTrainerId(Long trainerId) {
        this.trainerId = trainerId;
    }

    public String getTechnology() {
        return technology;
    }

    public void setTechnology(String technology) {
        this.technology = technology;
    }

    public InterviewStatus getStatus() {
        return status;
    }

    public void setStatus(InterviewStatus status) {
        this.status = status;
    }

    public BigDecimal getObtainedMarks() {
        return obtainedMarks;
    }

    public void setObtainedMarks(BigDecimal obtainedMarks) {
        this.obtainedMarks = obtainedMarks;
    }

    public BigDecimal getMaximumMarks() {
        return maximumMarks;
    }

    public void setMaximumMarks(BigDecimal maximumMarks) {
        this.maximumMarks = maximumMarks;
    }

    public BigDecimal getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(BigDecimal totalScore) {
        this.totalScore = totalScore;
    }

    public String getOverallFeedback() {
        return overallFeedback;
    }

    public void setOverallFeedback(String overallFeedback) {
        this.overallFeedback = overallFeedback;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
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

    public List<MockInterviewAnswerDto> getAnswers() {
        return answers;
    }

    public void setAnswers(List<MockInterviewAnswerDto> answers) {
        this.answers = answers;
    }
}
