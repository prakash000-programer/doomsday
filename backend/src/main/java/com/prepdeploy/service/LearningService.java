package com.prepdeploy.service;

import com.prepdeploy.dto.LearningDtos.*;
import com.prepdeploy.entity.LearningProgress;
import com.prepdeploy.entity.LearningResource;
import com.prepdeploy.repository.LearningProgressRepository;
import com.prepdeploy.repository.LearningResourceRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LearningService {

    private final LearningResourceRepository resourceRepo;
    private final LearningProgressRepository progressRepo;

    public LearningService(LearningResourceRepository resourceRepo,
                           LearningProgressRepository progressRepo) {
        this.resourceRepo = resourceRepo;
        this.progressRepo = progressRepo;
    }

    // ---------- Resources ----------
    public ResourceResponse createResource(ResourceRequest req) {
        LearningResource r = new LearningResource(req.title(), req.technology(), req.topic(),
                req.resourceType(), req.difficultyLevel(), req.estimatedMinutes(),
                req.description(), req.content(), req.url());
        return ResourceResponse.from(resourceRepo.save(r));
    }

    public List<ResourceResponse> getAllResources() {
        return resourceRepo.findAll().stream().map(ResourceResponse::from).toList();
    }

    public List<ResourceResponse> getByTechnology(String technology) {
        return resourceRepo.findByTechnologyIgnoreCase(technology)
                .stream().map(ResourceResponse::from).toList();
    }

    public List<ResourceResponse> search(String keyword) {
        return resourceRepo
                .findByTitleContainingIgnoreCaseOrTopicContainingIgnoreCaseOrTechnologyContainingIgnoreCase(
                        keyword, keyword, keyword)
                .stream().map(ResourceResponse::from).toList();
    }

    public ResourceResponse updateResource(Long id, ResourceRequest req) {
        LearningResource r = resourceRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Resource not found: " + id));
        r.setTitle(req.title()); r.setTechnology(req.technology()); r.setTopic(req.topic());
        r.setResourceType(req.resourceType()); r.setDifficultyLevel(req.difficultyLevel());
        r.setEstimatedMinutes(req.estimatedMinutes()); r.setDescription(req.description());
        r.setContent(req.content()); r.setUrl(req.url());
        return ResourceResponse.from(resourceRepo.save(r));
    }

    public void deleteResource(Long id) { resourceRepo.deleteById(id); }

    // ---------- Recommendations (weak topics from Member 3) ----------
    public List<Recommendation> recommendForWeakTopics(WeakTopicRequest req) {
        return req.weakTopics().stream().map(wt -> {
            List<LearningResource> matched =
                    resourceRepo.findByTechnologyIgnoreCaseAndTopicIgnoreCase(wt.technology(), wt.topic());
            if (matched.isEmpty()) { // fallback: technology-level resources
                matched = resourceRepo.findByTechnologyIgnoreCase(wt.technology());
            }
            return new Recommendation(wt.technology(), wt.topic(),
                    matched.stream().map(ResourceResponse::from).toList());
        }).toList();
    }

    // ---------- Progress ----------
    public ProgressResponse saveProgress(ProgressRequest req) {
        LearningProgress p = progressRepo
                .findByAssociateIdAndResourceId(req.associateId(), req.resourceId())
                .orElseGet(() -> {
                    LearningResource r = resourceRepo.findById(req.resourceId())
                            .orElseThrow(() -> new RuntimeException("Resource not found: " + req.resourceId()));
                    return new LearningProgress(req.associateId(), r);
                });

        String status = req.status() == null ? "IN_PROGRESS" : req.status();
        p.setStatus(status);
        p.setProgressPercent("COMPLETED".equals(status) ? 100
                : (req.progressPercent() == null ? p.getProgressPercent() : req.progressPercent()));
        p.setLastAccessedAt(LocalDateTime.now());
        if ("COMPLETED".equals(status)) p.setCompletedAt(LocalDateTime.now());

        return ProgressResponse.from(progressRepo.save(p));
    }

    public List<ProgressResponse> getProgress(Long associateId) {
        return progressRepo.findByAssociateId(associateId)
                .stream().map(ProgressResponse::from).toList();
    }

    public ProgressSummary getSummary(Long associateId) {
        List<LearningProgress> list = progressRepo.findByAssociateId(associateId);
        long completed = list.stream().filter(p -> "COMPLETED".equals(p.getStatus())).count();
        long inProgress = list.stream().filter(p -> "IN_PROGRESS".equals(p.getStatus())).count();
        long notStarted = list.stream().filter(p -> "NOT_STARTED".equals(p.getStatus())).count();
        double overall = list.isEmpty() ? 0
                : list.stream().mapToInt(LearningProgress::getProgressPercent).average().orElse(0);
        return new ProgressSummary(associateId, list.size(), completed, inProgress, notStarted, overall);
    }
}