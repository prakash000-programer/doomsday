package com.prepdeploy.dto;

import java.util.List;

/** An assessment as shown in the catalogue. Counts are calculated from its questions. */
public record AssessmentResponse(
        Long assessmentId,
        String title,
        String description,
        int durationMinutes,
        int questionCount,
        int totalMarks,
        List<String> technologies,
        List<String> topics) {
}
