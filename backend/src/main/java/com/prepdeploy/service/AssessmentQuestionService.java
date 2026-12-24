package com.prepdeploy.service;

import com.prepdeploy.dto.QuestionRequest;
import com.prepdeploy.dto.QuestionResponse;
import com.prepdeploy.entity.Assessment;
import com.prepdeploy.entity.AssessmentQuestion;
import com.prepdeploy.entity.DifficultyLevel;
import com.prepdeploy.exception.InvalidRequestException;
import com.prepdeploy.exception.ResourceNotFoundException;
import com.prepdeploy.repository.AssessmentQuestionRepository;
import com.prepdeploy.repository.AssessmentRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Question bank: create, read, update, delete and filter by technology or topic. */
@Service
@Transactional(readOnly = true)
public class AssessmentQuestionService {

    private final AssessmentQuestionRepository questionRepository;
    private final AssessmentRepository assessmentRepository;

    public AssessmentQuestionService(AssessmentQuestionRepository questionRepository,
                                     AssessmentRepository assessmentRepository) {
        this.questionRepository = questionRepository;
        this.assessmentRepository = assessmentRepository;
    }

    @Transactional
    public QuestionResponse createQuestion(QuestionRequest request) {
        AssessmentQuestion question = new AssessmentQuestion();
        applyRequest(question, request);
        return QuestionResponse.from(questionRepository.save(question));
    }

    /** Every filter is optional. Text filters ignore upper and lower case. */
    public List<QuestionResponse> getQuestions(Long assessmentId, String technology, String topic,
                                               DifficultyLevel difficultyLevel) {
        List<Specification<AssessmentQuestion>> filters = new ArrayList<>();
        if (assessmentId != null) {
            filters.add((root, query, cb) -> cb.equal(root.get("assessment").get("id"), assessmentId));
        }
        if (hasText(technology)) {
            filters.add(equalsIgnoreCase("technology", technology));
        }
        if (hasText(topic)) {
            filters.add(equalsIgnoreCase("topic", topic));
        }
        if (difficultyLevel != null) {
            filters.add((root, query, cb) -> cb.equal(root.get("difficultyLevel"), difficultyLevel));
        }
        return questionRepository.findAll(Specification.allOf(filters), Sort.by("id")).stream()
                .map(QuestionResponse::from)
                .toList();
    }

    public QuestionResponse getQuestion(Long questionId) {
        return QuestionResponse.from(findQuestion(questionId));
    }

    @Transactional
    public QuestionResponse updateQuestion(Long questionId, QuestionRequest request) {
        AssessmentQuestion question = findQuestion(questionId);
        applyRequest(question, request);
        return QuestionResponse.from(question);
    }

    @Transactional
    public void deleteQuestion(Long questionId) {
        questionRepository.delete(findQuestion(questionId));
    }

    private AssessmentQuestion findQuestion(Long questionId) {
        return questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question", questionId));
    }

    private void applyRequest(AssessmentQuestion question, QuestionRequest request) {
        Assessment assessment = assessmentRepository.findById(request.assessmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Assessment", request.assessmentId()));

        // Two identical options would make a correct answer look wrong.
        long distinctOptions = Stream.of(request.optionA(), request.optionB(), request.optionC(), request.optionD())
                .map(String::trim).distinct().count();
        if (distinctOptions < 4) {
            throw new InvalidRequestException("The four options must be different from each other");
        }

        question.setAssessment(assessment);
        question.setQuestionText(request.questionText().trim());
        question.setTechnology(request.technology().trim());
        question.setTopic(request.topic().trim());
        question.setOptionA(request.optionA().trim());
        question.setOptionB(request.optionB().trim());
        question.setOptionC(request.optionC().trim());
        question.setOptionD(request.optionD().trim());
        question.setCorrectAnswer(request.correctAnswer());
        question.setDifficultyLevel(request.difficultyLevel());
        question.setMarks(request.marks());
    }

    private Specification<AssessmentQuestion> equalsIgnoreCase(String field, String value) {
        return (root, query, cb) ->
                cb.equal(cb.lower(root.get(field)), AssessmentScoringService.normalize(value));
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
