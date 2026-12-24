package com.prepdeploy.service;

import com.prepdeploy.dto.InterviewQuestionRequestDto;
import com.prepdeploy.dto.InterviewQuestionResponseDto;
import com.prepdeploy.entity.InterviewQuestion;
import com.prepdeploy.entity.QuestionDifficulty;
import com.prepdeploy.exception.ResourceNotFoundException;
import com.prepdeploy.repository.InterviewQuestionRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InterviewQuestionService {

    private final InterviewQuestionRepository questionRepository;

    public InterviewQuestionService(InterviewQuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    @Transactional(readOnly = true)
    public List<String> getAvailableTechnologies() {
        return questionRepository.findDistinctActiveTechnologies();
    }

    @Transactional(readOnly = true)
    public List<InterviewQuestionResponseDto> getActiveQuestions(String technology,
                                                                 String topic,
                                                                 QuestionDifficulty difficulty) {
        String normalizedTechnology = normalizeOptional(technology);
        String normalizedTopic = normalizeOptional(topic);

        return questionRepository.findActiveByFilters(normalizedTechnology, normalizedTopic, difficulty)
                .stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public InterviewQuestionResponseDto getQuestionById(Long id) {
        InterviewQuestion question = findQuestionOrThrow(id);
        return toResponseDto(question);
    }

    @Transactional
    public InterviewQuestionResponseDto createQuestion(InterviewQuestionRequestDto request) {
        validateRequest(request);

        InterviewQuestion question = new InterviewQuestion(
                request.getTechnology().trim(),
                request.getTopic().trim(),
                request.getDifficulty(),
                request.getQuestionText().trim(),
                request.getMaxMarks(),
                request.getActive() != null ? request.getActive() : Boolean.TRUE,
                null
        );

        InterviewQuestion saved = questionRepository.save(question);
        return toResponseDto(saved);
    }

    @Transactional
    public InterviewQuestionResponseDto updateQuestion(Long id, InterviewQuestionRequestDto request) {
        validateRequest(request);

        InterviewQuestion question = findQuestionOrThrow(id);
        question.setTechnology(request.getTechnology().trim());
        question.setTopic(request.getTopic().trim());
        question.setDifficulty(request.getDifficulty());
        question.setQuestionText(request.getQuestionText().trim());
        question.setMaxMarks(request.getMaxMarks());
        if (request.getActive() != null) {
            question.setActive(request.getActive());
        }

        InterviewQuestion updated = questionRepository.save(question);
        return toResponseDto(updated);
    }

    @Transactional
    public InterviewQuestionResponseDto updateQuestionStatus(Long id, boolean active) {
        InterviewQuestion question = findQuestionOrThrow(id);
        question.setActive(active);
        InterviewQuestion updated = questionRepository.save(question);
        return toResponseDto(updated);
    }

    private InterviewQuestion findQuestionOrThrow(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Question ID must be a positive number");
        }
        return questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interview question not found with id: " + id));
    }

    private void validateRequest(InterviewQuestionRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("Question request body must not be null");
        }
        if (isBlank(request.getTechnology())) {
            throw new IllegalArgumentException("Technology is required");
        }
        if (isBlank(request.getTopic())) {
            throw new IllegalArgumentException("Topic is required");
        }
        if (request.getDifficulty() == null) {
            throw new IllegalArgumentException("Difficulty is required");
        }
        if (isBlank(request.getQuestionText())) {
            throw new IllegalArgumentException("Question text is required");
        }
        if (request.getMaxMarks() == null || request.getMaxMarks() < 1 || request.getMaxMarks() > 100) {
            throw new IllegalArgumentException("Maximum marks must be between 1 and 100");
        }
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private InterviewQuestionResponseDto toResponseDto(InterviewQuestion question) {
        return new InterviewQuestionResponseDto(
                question.getId(),
                question.getTechnology(),
                question.getTopic(),
                question.getDifficulty(),
                question.getQuestionText(),
                question.getMaxMarks(),
                question.getActive(),
                question.getCreatedAt()
        );
    }
}
