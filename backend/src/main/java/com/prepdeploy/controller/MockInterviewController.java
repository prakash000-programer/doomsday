package com.prepdeploy.controller;

import com.prepdeploy.dto.AssociateInterviewScoreSummaryDto;
import com.prepdeploy.dto.MockInterviewDetailDto;
import com.prepdeploy.dto.MockInterviewSummaryDto;
import com.prepdeploy.dto.StartMockInterviewRequestDto;
import com.prepdeploy.dto.SubmitMockInterviewRequestDto;
import com.prepdeploy.service.MockInterviewService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/mock-interviews")
public class MockInterviewController {

    private static final String ASSOCIATE_ID_HEADER = "X-Associate-Id";

    private final MockInterviewService mockInterviewService;

    public MockInterviewController(MockInterviewService mockInterviewService) {
        this.mockInterviewService = mockInterviewService;
    }

    @PostMapping
    public ResponseEntity<MockInterviewDetailDto> startInterview(
            @RequestHeader(ASSOCIATE_ID_HEADER) Long associateId,
            @Valid @RequestBody StartMockInterviewRequestDto request) {
        MockInterviewDetailDto created = mockInterviewService.startInterview(associateId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/my-history")
    public ResponseEntity<List<MockInterviewSummaryDto>> getMyHistory(
            @RequestHeader(ASSOCIATE_ID_HEADER) Long associateId) {
        return ResponseEntity.ok(mockInterviewService.getAssociateHistory(associateId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MockInterviewDetailDto> getInterviewById(
            @PathVariable Long id,
            @RequestHeader(ASSOCIATE_ID_HEADER) Long associateId) {
        return ResponseEntity.ok(mockInterviewService.getInterviewById(id, associateId));
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<MockInterviewDetailDto> submitInterview(
            @PathVariable Long id,
            @RequestHeader(ASSOCIATE_ID_HEADER) Long associateId,
            @Valid @RequestBody SubmitMockInterviewRequestDto request) {
        return ResponseEntity.ok(mockInterviewService.submitInterview(id, associateId, request));
    }

    @GetMapping("/associates/{associateId}/score-summary")
    public ResponseEntity<AssociateInterviewScoreSummaryDto> getScoreSummary(
            @PathVariable Long associateId) {
        return ResponseEntity.ok(mockInterviewService.getAssociateScoreSummary(associateId));
    }
}
