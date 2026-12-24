package com.prepdeploy.dto;

import java.util.List;

/**
 * Integration contract for Member 4. Agree any change with Member 4 first.
 *
 * @param assessmentResultId the newest result used, or null if the associate has no relevant
 *                           result yet ("not assessed" is different from "no weak topics")
 */
public record WeakTopicsResponse(
        Long associateId,
        Long assessmentResultId,
        List<WeakTopicResponse> weakTopics) {
}
