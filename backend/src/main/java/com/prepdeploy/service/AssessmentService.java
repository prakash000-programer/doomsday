package com.prepdeploy.service;

import com.prepdeploy.dto.AssessmentResponse;
import com.prepdeploy.dto.AssessmentResultResponse;
import com.prepdeploy.dto.CreateAssessmentRequest;
import com.prepdeploy.dto.QuestionResponse;
import com.prepdeploy.dto.SubmitAssessmentRequest;
import com.prepdeploy.dto.WeakTopicResponse;
import com.prepdeploy.dto.WeakTopicsResponse;
import com.prepdeploy.entity.Assessment;
import com.prepdeploy.entity.AssessmentQuestion;
import com.prepdeploy.entity.AssessmentResult;
import com.prepdeploy.entity.AssessmentTopicResult;
import com.prepdeploy.exception.ConflictException;
import com.prepdeploy.exception.ResourceNotFoundException;
import com.prepdeploy.integration.SharedDataGateway;
import com.prepdeploy.repository.AssessmentQuestionRepository;
import com.prepdeploy.repository.AssessmentRepository;
import com.prepdeploy.repository.AssessmentResultRepository;
import com.prepdeploy.service.AssessmentScoringService.ScoreSummary;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Assessments, submissions and stored results. */
@Service
@Transactional(readOnly = true)
public class AssessmentService {

    private final AssessmentRepository assessmentRepository;
    private final AssessmentQuestionRepository questionRepository;
    private final AssessmentResultRepository resultRepository;
    private final AssessmentScoringService scoringService;
    private final SharedDataGateway sharedData;

    public AssessmentService(AssessmentRepository assessmentRepository,
                             AssessmentQuestionRepository questionRepository,
                             AssessmentResultRepository resultRepository,
                             AssessmentScoringService scoringService,
                             SharedDataGateway sharedData) {
        this.assessmentRepository = assessmentRepository;
        this.questionRepository = questionRepository;
        this.resultRepository = resultRepository;
        this.scoringService = scoringService;
        this.sharedData = sharedData;
    }

    @Transactional
    public AssessmentResponse createAssessment(CreateAssessmentRequest request) {
        String title = request.title().trim();
        if (assessmentRepository.existsByTitleIgnoreCase(title)) {
            throw new ConflictException("An assessment named '" + title + "' already exists");
        }
        String description = request.description() == null ? null : request.description().trim();
        Assessment saved = assessmentRepository.save(
                new Assessment(title, description, request.durationMinutes()));
        return toResponse(saved, List.of());
    }

    public List<AssessmentResponse> getAssessments() {
        // One query for all questions, grouped in memory, instead of one query per assessment.
        Map<Long, List<AssessmentQuestion>> questionsByAssessment = questionRepository.findAll(Sort.by("id"))
                .stream()
                .collect(Collectors.groupingBy(question -> question.getAssessment().getId()));
        return assessmentRepository.findAll(Sort.by("id")).stream()
                .map(assessment -> toResponse(assessment,
                        questionsByAssessment.getOrDefault(assessment.getId(), List.of())))
                .toList();
    }

    public AssessmentResponse getAssessment(Long assessmentId) {
        return toResponse(findAssessment(assessmentId),
                questionRepository.findByAssessmentIdOrderById(assessmentId));
    }

    /** Questions for taking the assessment. QuestionResponse never contains the correct answer. */
    public List<QuestionResponse> getQuestions(Long assessmentId) {
        findAssessment(assessmentId);
        return questionRepository.findByAssessmentIdOrderById(assessmentId).stream()
                .map(QuestionResponse::from)
                .toList();
    }

    @Transactional
    public AssessmentResultResponse submitAssessment(Long assessmentId, SubmitAssessmentRequest request) {
        Assessment assessment = findAssessment(assessmentId);
        requireAssociate(request.associateId());

        List<AssessmentQuestion> questions = questionRepository.findByAssessmentIdOrderById(assessmentId);
        if (questions.isEmpty()) {
            throw new ConflictException("Assessment " + assessmentId + " has no questions yet");
        }

        ScoreSummary score = scoringService.score(questions, request.answers());
        AssessmentResult saved = resultRepository.save(toEntity(assessment, request.associateId(), score));
        return AssessmentResultResponse.from(saved);
    }

    public AssessmentResultResponse getResult(Long resultId) {
        return AssessmentResultResponse.from(findResult(resultId));
    }

    public List<AssessmentResultResponse> getResultsOfAssociate(Long associateId) {
        requireAssociate(associateId);
        return resultRepository.findAllWithTopicsByAssociateId(associateId).stream()
                .map(AssessmentResultResponse::from)
                .toList();
    }

    /** Weak topics of one specific result (Member 4 contract). */
    public WeakTopicsResponse getWeakTopicsOfResult(Long resultId) {
        AssessmentResult result = findResult(resultId);
        List<WeakTopicResponse> weakTopics = result.getTopicResults().stream()
                .filter(AssessmentTopicResult::isWeakTopic)
                .map(WeakTopicResponse::from)
                .toList();
        return new WeakTopicsResponse(result.getAssociateId(), result.getId(), weakTopics);
    }

    private Assessment findAssessment(Long assessmentId) {
        return assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment", assessmentId));
    }

    private AssessmentResult findResult(Long resultId) {
        return resultRepository.findWithTopicsById(resultId)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment result", resultId));
    }

    private void requireAssociate(Long associateId) {
        if (sharedData.findAssociate(associateId).isEmpty()) {
            throw new ResourceNotFoundException("Associate", associateId);
        }
    }

    private AssessmentResult toEntity(Assessment assessment, Long associateId, ScoreSummary score) {
        AssessmentResult result = new AssessmentResult();
        result.setAssessment(assessment);
        result.setAssociateId(associateId);
        result.setMarksObtained(score.marksObtained());
        result.setTotalMarks(score.totalMarks());
        result.setScorePercentage(score.scorePercentage());
        result.setTotalQuestions(score.totalQuestions());
        result.setAnsweredQuestions(score.answeredQuestions());
        result.setCorrectAnswers(score.correctAnswers());
        result.setSubmittedAt(Instant.now());
        score.topicScores().forEach(topic -> result.addTopicResult(new AssessmentTopicResult(
                topic.technology(), topic.topic(), topic.marksObtained(), topic.totalMarks(),
                topic.scorePercentage(), topic.weakTopic(), topic.recommendation())));
        return result;
    }

    private AssessmentResponse toResponse(Assessment assessment, List<AssessmentQuestion> questions) {
        return new AssessmentResponse(
                assessment.getId(),
                assessment.getTitle(),
                assessment.getDescription(),
                assessment.getDurationMinutes(),
                questions.size(),
                questions.stream().mapToInt(AssessmentQuestion::getMarks).sum(),
                questions.stream().map(AssessmentQuestion::getTechnology).distinct().toList(),
                questions.stream().map(AssessmentQuestion::getTopic).distinct().toList());
    }
}
