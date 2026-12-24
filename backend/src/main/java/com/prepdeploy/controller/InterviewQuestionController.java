package com.prepdeploy.controller;

import com.prepdeploy.dto.InterviewQuestionRequestDto;
import com.prepdeploy.dto.InterviewQuestionResponseDto;
import com.prepdeploy.dto.QuestionStatusUpdateRequestDto;
import com.prepdeploy.entity.QuestionDifficulty;
import com.prepdeploy.service.InterviewQuestionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/interview-questions")
public class InterviewQuestionController {

    private final InterviewQuestionService questionService;

    public InterviewQuestionController(InterviewQuestionService questionService) {
        this.questionService = questionService;
    }

    @GetMapping("/technologies")
    public ResponseEntity<List<String>> getAvailableTechnologies() {
        return ResponseEntity.ok(questionService.getAvailableTechnologies());
    }

    @GetMapping
    public ResponseEntity<List<InterviewQuestionResponseDto>> getActiveQuestions(
            @RequestParam(required = false) String technology,
            @RequestParam(required = false) String topic,
            @RequestParam(required = false) QuestionDifficulty difficulty) {
        return ResponseEntity.ok(questionService.getActiveQuestions(technology, topic, difficulty));
    }

    @PostMapping
    public ResponseEntity<InterviewQuestionResponseDto> createQuestion(
            @Valid @RequestBody InterviewQuestionRequestDto request) {
        InterviewQuestionResponseDto created = questionService.createQuestion(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<InterviewQuestionResponseDto> updateQuestion(
            @PathVariable Long id,
            @Valid @RequestBody InterviewQuestionRequestDto request) {
        return ResponseEntity.ok(questionService.updateQuestion(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<InterviewQuestionResponseDto> updateQuestionStatus(
            @PathVariable Long id,
            @Valid @RequestBody QuestionStatusUpdateRequestDto request) {
        return ResponseEntity.ok(questionService.updateQuestionStatus(id, request.getActive()));
    }
}
