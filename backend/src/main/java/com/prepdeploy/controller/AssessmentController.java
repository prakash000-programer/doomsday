package com.prepdeploy.controller;

import com.prepdeploy.dto.AssessmentResponse;
import com.prepdeploy.dto.AssessmentResultResponse;
import com.prepdeploy.dto.CreateAssessmentRequest;
import com.prepdeploy.dto.QuestionResponse;
import com.prepdeploy.dto.SubmitAssessmentRequest;
import com.prepdeploy.dto.WeakTopicsResponse;
import com.prepdeploy.service.AssessmentService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/assessments")
public class AssessmentController {

    private final AssessmentService assessmentService;

    public AssessmentController(AssessmentService assessmentService) {
        this.assessmentService = assessmentService;
    }

    @PostMapping
    public ResponseEntity<AssessmentResponse> createAssessment(@Valid @RequestBody CreateAssessmentRequest request) {
        AssessmentResponse created = assessmentService.createAssessment(request);
        return ResponseEntity.created(URI.create("/api/v1/assessments/" + created.assessmentId())).body(created);
    }

    @GetMapping
    public List<AssessmentResponse> getAssessments() {
        return assessmentService.getAssessments();
    }

    @GetMapping("/{assessmentId}")
    public AssessmentResponse getAssessment(@PathVariable Long assessmentId) {
        return assessmentService.getAssessment(assessmentId);
    }

    @GetMapping("/{assessmentId}/questions")
    public List<QuestionResponse> getQuestions(@PathVariable Long assessmentId) {
        return assessmentService.getQuestions(assessmentId);
    }

    /** Scores and stores the submission. Every call creates a new result, so retakes are kept. */
    @PostMapping("/{assessmentId}/submit")
    public ResponseEntity<AssessmentResultResponse> submitAssessment(
            @PathVariable Long assessmentId, @Valid @RequestBody SubmitAssessmentRequest request) {
        AssessmentResultResponse result = assessmentService.submitAssessment(assessmentId, request);
        return ResponseEntity.created(URI.create("/api/v1/assessments/results/" + result.assessmentResultId()))
                .body(result);
    }

    @GetMapping("/results")
    public List<AssessmentResultResponse> getResultsOfAssociate(@RequestParam Long associateId) {
        return assessmentService.getResultsOfAssociate(associateId);
    }

    @GetMapping("/results/{resultId}")
    public AssessmentResultResponse getResult(@PathVariable Long resultId) {
        return assessmentService.getResult(resultId);
    }

    @GetMapping("/results/{resultId}/weak-topics")
    public WeakTopicsResponse getWeakTopicsOfResult(@PathVariable Long resultId) {
        return assessmentService.getWeakTopicsOfResult(resultId);
    }
}
