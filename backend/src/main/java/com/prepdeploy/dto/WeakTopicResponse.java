package com.prepdeploy.dto;

import com.prepdeploy.entity.AssessmentTopicResult;
import com.prepdeploy.entity.RecommendationCategory;
import java.math.BigDecimal;

/** One weak topic, including the result it came from. */
public record WeakTopicResponse(
        Long assessmentResultId,
        String technology,
        String topic,
        BigDecimal scorePercentage,
        boolean weakTopic,
        RecommendationCategory recommendation) {

    public static WeakTopicResponse from(AssessmentTopicResult topicResult) {
        return new WeakTopicResponse(
                topicResult.getAssessmentResult().getId(),
                topicResult.getTechnology(),
                topicResult.getTopic(),
                topicResult.getScorePercentage(),
                topicResult.isWeakTopic(),
                topicResult.getRecommendation());
    }
}
