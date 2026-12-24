package com.prepdeploy.dto;

public class TrainerDashboardSummaryDto {

    private long totalAssigned;
    private long submittedCount;
    private long underReviewCount;
    private long pendingCount;
    private long evaluatedCount;

    public TrainerDashboardSummaryDto() {
    }

    public TrainerDashboardSummaryDto(long submittedCount, long underReviewCount, long evaluatedCount) {
        this.submittedCount = submittedCount;
        this.underReviewCount = underReviewCount;
        this.pendingCount = submittedCount + underReviewCount;
        this.evaluatedCount = evaluatedCount;
        this.totalAssigned = this.pendingCount + this.evaluatedCount;
    }

    public long getTotalAssigned() {
        return totalAssigned;
    }

    public void setTotalAssigned(long totalAssigned) {
        this.totalAssigned = totalAssigned;
    }

    public long getSubmittedCount() {
        return submittedCount;
    }

    public void setSubmittedCount(long submittedCount) {
        this.submittedCount = submittedCount;
    }

    public long getUnderReviewCount() {
        return underReviewCount;
    }

    public void setUnderReviewCount(long underReviewCount) {
        this.underReviewCount = underReviewCount;
    }

    public long getPendingCount() {
        return pendingCount;
    }

    public void setPendingCount(long pendingCount) {
        this.pendingCount = pendingCount;
    }

    public long getEvaluatedCount() {
        return evaluatedCount;
    }

    public void setEvaluatedCount(long evaluatedCount) {
        this.evaluatedCount = evaluatedCount;
    }
}
