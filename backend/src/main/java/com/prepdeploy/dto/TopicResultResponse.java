package com.prepdeploy.dto;

import com.prepdeploy.entity.AssessmentTopicResult;
import com.prepdeploy.entity.RecommendationCategory;
import java.math.BigDecimal;

public record TopicResultResponse(
        String technology,
        String topic,
        int marksObtained,
        int totalMarks,
        BigDecimal scorePercentage,
        boolean weakTopic,
        RecommendationCategory recommendation) {

    public static TopicResultResponse from(AssessmentTopicResult topicResult) {
        return new TopicResultResponse(
                topicResult.getTechnology(),
                topicResult.getTopic(),
                topicResult.getMarksObtained(),
                topicResult.getTotalMarks(),
                topicResult.getScorePercentage(),
                topicResult.isWeakTopic(),
                topicResult.getRecommendation());
    }
}
