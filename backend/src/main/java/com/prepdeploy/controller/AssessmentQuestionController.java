package com.prepdeploy.controller;

import com.prepdeploy.dto.QuestionRequest;
import com.prepdeploy.dto.QuestionResponse;
import com.prepdeploy.entity.DifficultyLevel;
import com.prepdeploy.service.AssessmentQuestionService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Question bank. Restrict these endpoints to trainers or admins once the team adds login. */
@RestController
@RequestMapping("/api/v1/assessment-questions")
public class AssessmentQuestionController {

    private final AssessmentQuestionService questionService;

    public AssessmentQuestionController(AssessmentQuestionService questionService) {
        this.questionService = questionService;
    }

    @PostMapping
    public ResponseEntity<QuestionResponse> createQuestion(@Valid @RequestBody QuestionRequest request) {
        QuestionResponse created = questionService.createQuestion(request);
        return ResponseEntity.created(URI.create("/api/v1/assessment-questions/" + created.questionId()))
                .body(created);
    }

    @GetMapping
    public List<QuestionResponse> getQuestions(@RequestParam(required = false) Long assessmentId,
                                               @RequestParam(required = false) String technology,
                                               @RequestParam(required = false) String topic,
                                               @RequestParam(required = false) DifficultyLevel difficultyLevel) {
        return questionService.getQuestions(assessmentId, technology, topic, difficultyLevel);
    }

    @GetMapping("/{questionId}")
    public QuestionResponse getQuestion(@PathVariable Long questionId) {
        return questionService.getQuestion(questionId);
    }

    @PutMapping("/{questionId}")
    public QuestionResponse updateQuestion(@PathVariable Long questionId,
                                           @Valid @RequestBody QuestionRequest request) {
        return questionService.updateQuestion(questionId, request);
    }

    @DeleteMapping("/{questionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteQuestion(@PathVariable Long questionId) {
        questionService.deleteQuestion(questionId);
    }
}
