package com.prepdeploy.controller;

import com.prepdeploy.dto.LearningDtos.*;
import com.prepdeploy.service.LearningService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/learning")
@CrossOrigin(origins = "http://localhost:5173")
public class LearningController {

    private final LearningService service;

    public LearningController(LearningService service) { this.service = service; }

    // Resources
    @PostMapping("/resources")
    @ResponseStatus(HttpStatus.CREATED)
    public ResourceResponse create(@RequestBody ResourceRequest req) {
        return service.createResource(req);
    }

    @GetMapping("/resources")
    public List<ResourceResponse> getAll() { return service.getAllResources(); }

    @GetMapping("/resources/technology/{technology}")
    public List<ResourceResponse> byTechnology(@PathVariable String technology) {
        return service.getByTechnology(technology);
    }

    @GetMapping("/resources/search")
    public List<ResourceResponse> search(@RequestParam String keyword) {
        return service.search(keyword);
    }

    @PutMapping("/resources/{id}")
    public ResourceResponse update(@PathVariable Long id, @RequestBody ResourceRequest req) {
        return service.updateResource(id, req);
    }

    @DeleteMapping("/resources/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.deleteResource(id); }

    // Weak-topic recommendations (Member 3 sends weak topics here)
    @PostMapping("/recommendations/weak-topics")
    public List<Recommendation> recommendations(@RequestBody WeakTopicRequest req) {
        return service.recommendForWeakTopics(req);
    }

    // Progress
    @PostMapping("/progress")
    public ProgressResponse saveProgress(@RequestBody ProgressRequest req) {
        return service.saveProgress(req);
    }

    @GetMapping("/progress/associate/{associateId}")
    public List<ProgressResponse> progress(@PathVariable Long associateId) {
        return service.getProgress(associateId);
    }

    @GetMapping("/progress/associate/{associateId}/summary")
    public ProgressSummary summary(@PathVariable Long associateId) {
        return service.getSummary(associateId);
    }
}