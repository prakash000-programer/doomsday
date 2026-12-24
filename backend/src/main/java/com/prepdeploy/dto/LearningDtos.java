package com.prepdeploy.dto;

import com.prepdeploy.entity.LearningProgress;
import com.prepdeploy.entity.LearningResource;
import java.util.List;

public class LearningDtos {

    public record ResourceRequest(String title, String technology, String topic,
                                  String resourceType, String difficultyLevel,
                                  Integer estimatedMinutes, String description,
                                  String content, String url) {}

    public record ResourceResponse(Long id, String title, String technology, String topic,
                                   String resourceType, String difficultyLevel,
                                   Integer estimatedMinutes, String description,
                                   String content, String url) {
        public static ResourceResponse from(LearningResource r) {
            return new ResourceResponse(r.getId(), r.getTitle(), r.getTechnology(), r.getTopic(),
                    r.getResourceType(), r.getDifficultyLevel(), r.getEstimatedMinutes(),
                    r.getDescription(), r.getContent(), r.getUrl());
        }
    }

    // Member 3 (assessment module) sends weak topics in this format
    public record WeakTopic(String technology, String topic, Double score) {}
    public record WeakTopicRequest(Long associateId, List<WeakTopic> weakTopics) {}
    public record Recommendation(String technology, String topic, List<ResourceResponse> resources) {}

    public record ProgressRequest(Long associateId, Long resourceId, String status, Integer progressPercent) {}

    public record ProgressResponse(Long id, Long associateId, Long resourceId, String resourceTitle,
                                   String status, Integer progressPercent) {
        public static ProgressResponse from(LearningProgress p) {
            return new ProgressResponse(p.getId(), p.getAssociateId(), p.getResource().getId(),
                    p.getResource().getTitle(), p.getStatus(), p.getProgressPercent());
        }
    }

    public record ProgressSummary(Long associateId, long total, long completed,
                                  long inProgress, long notStarted, double overallPercent) {}
}