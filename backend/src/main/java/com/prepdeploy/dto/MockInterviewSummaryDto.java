package com.prepdeploy.dto;

import com.prepdeploy.entity.InterviewStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class MockInterviewSummaryDto {

    private Long id;
    private String technology;
    private InterviewStatus status;
    private BigDecimal maximumMarks;
    private BigDecimal totalScore;
    private LocalDateTime startedAt;
    private LocalDateTime submittedAt;
    private LocalDateTime evaluatedAt;

    public MockInterviewSummaryDto() {
    }

    public MockInterviewSummaryDto(Long id,
                                   String technology,
                                   InterviewStatus status,
                                   BigDecimal maximumMarks,
                                   BigDecimal totalScore,
                                   LocalDateTime startedAt,
                                   LocalDateTime submittedAt,
                                   LocalDateTime evaluatedAt) {
        this.id = id;
        this.technology = technology;
        this.status = status;
        this.maximumMarks = maximumMarks;
        this.totalScore = totalScore;
        this.startedAt = startedAt;
        this.submittedAt = submittedAt;
        this.evaluatedAt = evaluatedAt;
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

    public InterviewStatus getStatus() {
        return status;
    }

    public void setStatus(InterviewStatus status) {
        this.status = status;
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
}
