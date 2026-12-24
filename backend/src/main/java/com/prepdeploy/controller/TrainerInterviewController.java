package com.prepdeploy.controller;

import com.prepdeploy.dto.EvaluateMockInterviewRequestDto;
import com.prepdeploy.dto.MockInterviewDetailDto;
import com.prepdeploy.dto.TrainerDashboardSummaryDto;
import com.prepdeploy.dto.TrainerInterviewSummaryItemDto;
import com.prepdeploy.entity.InterviewStatus;
import com.prepdeploy.service.TrainerInterviewService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/trainer/mock-interviews")
public class TrainerInterviewController {

    private static final String TRAINER_ID_HEADER = "X-Trainer-Id";

    private final TrainerInterviewService trainerInterviewService;

    public TrainerInterviewController(TrainerInterviewService trainerInterviewService) {
        this.trainerInterviewService = trainerInterviewService;
    }

    @GetMapping("/summary")
    public ResponseEntity<TrainerDashboardSummaryDto> getSummary(
            @RequestHeader(TRAINER_ID_HEADER) Long trainerId) {
        return ResponseEntity.ok(trainerInterviewService.getDashboardSummary(trainerId));
    }

    @GetMapping
    public ResponseEntity<List<TrainerInterviewSummaryItemDto>> getAssignedInterviews(
            @RequestHeader(TRAINER_ID_HEADER) Long trainerId,
            @RequestParam(required = false) InterviewStatus status,
            @RequestParam(required = false) String technology) {
        return ResponseEntity.ok(trainerInterviewService.getAssignedInterviews(trainerId, status, technology));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MockInterviewDetailDto> getAssignedInterviewDetail(
            @PathVariable Long id,
            @RequestHeader(TRAINER_ID_HEADER) Long trainerId) {
        return ResponseEntity.ok(trainerInterviewService.getAssignedInterviewDetail(id, trainerId));
    }

    @PatchMapping("/{id}/start-review")
    public ResponseEntity<MockInterviewDetailDto> startReview(
            @PathVariable Long id,
            @RequestHeader(TRAINER_ID_HEADER) Long trainerId) {
        return ResponseEntity.ok(trainerInterviewService.startReview(id, trainerId));
    }

    @PostMapping("/{id}/evaluate")
    public ResponseEntity<MockInterviewDetailDto> evaluateInterview(
            @PathVariable Long id,
            @RequestHeader(TRAINER_ID_HEADER) Long trainerId,
            @Valid @RequestBody EvaluateMockInterviewRequestDto request) {
        return ResponseEntity.ok(trainerInterviewService.evaluateInterview(id, trainerId, request));
    }
}
