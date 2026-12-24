package com.prepdeploy.dto;

import com.prepdeploy.entity.AssessmentResult;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record AssessmentResultResponse(
        Long assessmentResultId,
        Long assessmentId,
        String assessmentTitle,
        Long associateId,
        int marksObtained,
        int totalMarks,
        BigDecimal scorePercentage,
        int totalQuestions,
        int answeredQuestions,
        int correctAnswers,
        Instant submittedAt,
        List<TopicResultResponse> topicResults) {

    public static AssessmentResultResponse from(AssessmentResult result) {
        return new AssessmentResultResponse(
                result.getId(),
                result.getAssessment().getId(),
                result.getAssessment().getTitle(),
                result.getAssociateId(),
                result.getMarksObtained(),
                result.getTotalMarks(),
                result.getScorePercentage(),
                result.getTotalQuestions(),
                result.getAnsweredQuestions(),
                result.getCorrectAnswers(),
                result.getSubmittedAt(),
                result.getTopicResults().stream().map(TopicResultResponse::from).toList());
    }
}
