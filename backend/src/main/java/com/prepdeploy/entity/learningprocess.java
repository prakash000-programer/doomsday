package com.prepdeploy.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "learning_progress",
        uniqueConstraints = @UniqueConstraint(columnNames = {"associate_id", "resource_id"}))
public class LearningProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long associateId;

    @ManyToOne
    @JoinColumn(name = "resource_id")
    private LearningResource resource;

    private String status; // NOT_STARTED, IN_PROGRESS, COMPLETED
    private Integer progressPercent = 0;
    private LocalDateTime lastAccessedAt = LocalDateTime.now();
    private LocalDateTime completedAt;

    public LearningProgress() {}

    public LearningProgress(Long associateId, LearningResource resource) {
        this.associateId = associateId;
        this.resource = resource;
        this.status = "NOT_STARTED";
    }

    public Long getId() { return id; }
    public Long getAssociateId() { return associateId; }
    public void setAssociateId(Long associateId) { this.associateId = associateId; }
    public LearningResource getResource() { return resource; }
    public void setResource(LearningResource resource) { this.resource = resource; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getProgressPercent() { return progressPercent; }
    public void setProgressPercent(Integer progressPercent) { this.progressPercent = progressPercent; }
    public LocalDateTime getLastAccessedAt() { return lastAccessedAt; }
    public void setLastAccessedAt(LocalDateTime lastAccessedAt) { this.lastAccessedAt = lastAccessedAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
}