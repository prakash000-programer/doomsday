package com.prepdeploy.dto;

import java.math.BigDecimal;

public class AssociateInterviewScoreSummaryDto {

    private Long associateId;
    private long evaluatedCount;
    private BigDecimal latestScore;
    private BigDecimal averageScore;

    public AssociateInterviewScoreSummaryDto() {
    }

    public AssociateInterviewScoreSummaryDto(Long associateId,
                                             long evaluatedCount,
                                             BigDecimal latestScore,
                                             BigDecimal averageScore) {
        this.associateId = associateId;
        this.evaluatedCount = evaluatedCount;
        this.latestScore = latestScore;
        this.averageScore = averageScore;
    }

    public Long getAssociateId() {
        return associateId;
    }

    public void setAssociateId(Long associateId) {
        this.associateId = associateId;
    }

    public long getEvaluatedCount() {
        return evaluatedCount;
    }

    public void setEvaluatedCount(long evaluatedCount) {
        this.evaluatedCount = evaluatedCount;
    }

    public BigDecimal getLatestScore() {
        return latestScore;
    }

    public void setLatestScore(BigDecimal latestScore) {
        this.latestScore = latestScore;
    }

    public BigDecimal getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(BigDecimal averageScore) {
        this.averageScore = averageScore;
    }
}
