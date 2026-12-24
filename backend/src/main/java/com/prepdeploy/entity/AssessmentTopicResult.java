package com.prepdeploy.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "assessment_topic_result")
public class AssessmentTopicResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assessment_result_id", nullable = false)
    private AssessmentResult assessmentResult;

    @Column(name = "technology", nullable = false, length = 100)
    private String technology;

    @Column(name = "topic", nullable = false, length = 100)
    private String topic;

    @Column(name = "marks_obtained", nullable = false)
    private int marksObtained;

    @Column(name = "total_marks", nullable = false)
    private int totalMarks;

    @Column(name = "score_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal scorePercentage;

    @Column(name = "weak_topic", nullable = false)
    private boolean weakTopic;

    @Enumerated(EnumType.STRING)
    @Column(name = "recommendation", nullable = false, length = 30)
    private RecommendationCategory recommendation;

    /** Required by JPA. */
    protected AssessmentTopicResult() {
    }

    public AssessmentTopicResult(String technology, String topic, int marksObtained, int totalMarks,
                                 BigDecimal scorePercentage, boolean weakTopic,
                                 RecommendationCategory recommendation) {
        this.technology = technology;
        this.topic = topic;
        this.marksObtained = marksObtained;
        this.totalMarks = totalMarks;
        this.scorePercentage = scorePercentage;
        this.weakTopic = weakTopic;
        this.recommendation = recommendation;
    }

    void setAssessmentResult(AssessmentResult assessmentResult) {
        this.assessmentResult = assessmentResult;
    }

    public Long getId() {
        return id;
    }

    public AssessmentResult getAssessmentResult() {
        return assessmentResult;
    }

    public String getTechnology() {
        return technology;
    }

    public String getTopic() {
        return topic;
    }

    public int getMarksObtained() {
        return marksObtained;
    }

    public int getTotalMarks() {
        return totalMarks;
    }

    public BigDecimal getScorePercentage() {
        return scorePercentage;
    }

    public boolean isWeakTopic() {
        return weakTopic;
    }

    public RecommendationCategory getRecommendation() {
        return recommendation;
    }
}
