package com.prepdeploy.service;

import com.prepdeploy.dto.AnswerEvaluationItemDto;
import com.prepdeploy.dto.EvaluateMockInterviewRequestDto;
import com.prepdeploy.dto.MockInterviewAnswerDto;
import com.prepdeploy.dto.MockInterviewDetailDto;
import com.prepdeploy.dto.TrainerDashboardSummaryDto;
import com.prepdeploy.dto.TrainerInterviewSummaryItemDto;
import com.prepdeploy.entity.InterviewStatus;
import com.prepdeploy.entity.MockInterview;
import com.prepdeploy.entity.MockInterviewAnswer;
import com.prepdeploy.exception.ForbiddenAccessException;
import com.prepdeploy.exception.InvalidInterviewStateException;
import com.prepdeploy.exception.ResourceNotFoundException;
import com.prepdeploy.repository.MockInterviewAnswerRepository;
import com.prepdeploy.repository.MockInterviewRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TrainerInterviewService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final int MAX_QUESTION_FEEDBACK_LENGTH = 2000;
    private static final int MAX_OVERALL_FEEDBACK_LENGTH = 3000;

    private final MockInterviewRepository mockInterviewRepository;
    private final MockInterviewAnswerRepository answerRepository;

    public TrainerInterviewService(MockInterviewRepository mockInterviewRepository,
                                   MockInterviewAnswerRepository answerRepository) {
        this.mockInterviewRepository = mockInterviewRepository;
        this.answerRepository = answerRepository;
    }

    @Transactional(readOnly = true)
    public TrainerDashboardSummaryDto getDashboardSummary(Long trainerId) {
        validatePositiveId(trainerId, "Trainer ID");
        long submitted = mockInterviewRepository.countByTrainerIdAndStatus(trainerId, InterviewStatus.SUBMITTED);
        long underReview = mockInterviewRepository.countByTrainerIdAndStatus(trainerId, InterviewStatus.UNDER_REVIEW);
        long evaluated = mockInterviewRepository.countByTrainerIdAndStatus(trainerId, InterviewStatus.EVALUATED);
        return new TrainerDashboardSummaryDto(submitted, underReview, evaluated);
    }

    @Transactional(readOnly = true)
    public List<TrainerInterviewSummaryItemDto> getAssignedInterviews(Long trainerId,
                                                                      InterviewStatus status,
                                                                      String technology) {
        validatePositiveId(trainerId, "Trainer ID");
        if (status == InterviewStatus.IN_PROGRESS) {
            throw new IllegalArgumentException("In-progress interviews are not available on the trainer dashboard");
        }
        String normalizedTechnology = (technology == null || technology.isBlank()) ? null : technology.trim();

        return mockInterviewRepository.findAssignedForTrainer(trainerId, status, normalizedTechnology)
                .stream()
                .map(this::toSummaryItemDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public MockInterviewDetailDto getAssignedInterviewDetail(Long interviewId, Long trainerId) {
        validatePositiveId(interviewId, "Interview ID");
        validatePositiveId(trainerId, "Trainer ID");

        MockInterview interview = findInterviewOrThrow(interviewId);
        verifyTrainerOwnership(interview, trainerId);

        if (interview.getStatus() == InterviewStatus.IN_PROGRESS) {
            throw new InvalidInterviewStateException("Interview " + interviewId + " has not been submitted yet");
        }

        List<MockInterviewAnswer> answers = answerRepository.findByMockInterviewIdOrderByIdAsc(interviewId);
        return toDetailDto(interview, answers);
    }

    @Transactional
    public MockInterviewDetailDto startReview(Long interviewId, Long trainerId) {
        validatePositiveId(interviewId, "Interview ID");
        validatePositiveId(trainerId, "Trainer ID");

        MockInterview interview = findInterviewOrThrow(interviewId);
        verifyTrainerOwnership(interview, trainerId);

        if (interview.getStatus() != InterviewStatus.SUBMITTED) {
            throw new InvalidInterviewStateException(
                    "Only SUBMITTED interviews can be moved to UNDER_REVIEW (current status: "
                            + interview.getStatus() + ")"
            );
        }

        interview.setStatus(InterviewStatus.UNDER_REVIEW);
        MockInterview saved = mockInterviewRepository.save(interview);
        List<MockInterviewAnswer> answers = answerRepository.findByMockInterviewIdOrderByIdAsc(interviewId);
        return toDetailDto(saved, answers);
    }

    @Transactional
    public MockInterviewDetailDto evaluateInterview(Long interviewId,
                                                    Long trainerId,
                                                    EvaluateMockInterviewRequestDto request) {
        validatePositiveId(interviewId, "Interview ID");
        validatePositiveId(trainerId, "Trainer ID");
        if (request == null || request.getAnswerEvaluations() == null || request.getAnswerEvaluations().isEmpty()) {
            throw new IllegalArgumentException("Answer evaluations are required");
        }

        MockInterview interview = findInterviewOrThrow(interviewId);
        verifyTrainerOwnership(interview, trainerId);

        if (interview.getStatus() == InterviewStatus.EVALUATED) {
            throw new InvalidInterviewStateException(
                    "Interview " + interviewId + " has already been evaluated"
            );
        }
        if (interview.getStatus() != InterviewStatus.SUBMITTED
                && interview.getStatus() != InterviewStatus.UNDER_REVIEW) {
            throw new InvalidInterviewStateException(
                    "Interview " + interviewId + " must be SUBMITTED or UNDER_REVIEW to evaluate (current status: "
                            + interview.getStatus() + ")"
            );
        }

        List<MockInterviewAnswer> sessionAnswers = answerRepository.findByMockInterviewIdOrderByIdAsc(interviewId);
        if (sessionAnswers.isEmpty()) {
            throw new IllegalArgumentException("Interview " + interviewId + " has no answers to evaluate");
        }

        Map<Long, MockInterviewAnswer> answerById = new HashMap<>();
        BigDecimal maximumMarks = BigDecimal.ZERO;
        for (MockInterviewAnswer answer : sessionAnswers) {
            answerById.put(answer.getId(), answer);
            maximumMarks = maximumMarks.add(BigDecimal.valueOf(answer.getQuestion().getMaxMarks()));
        }

        if (maximumMarks.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Maximum marks must be positive");
        }

        Set<Long> evaluatedAnswerIds = new HashSet<>();
        BigDecimal obtainedMarks = BigDecimal.ZERO;
        LocalDateTime evaluatedAt = LocalDateTime.now();

        for (AnswerEvaluationItemDto item : request.getAnswerEvaluations()) {
            if (item == null || item.getAnswerId() == null) {
                throw new IllegalArgumentException("Each evaluation entry must include a valid answerId");
            }
            Long answerId = item.getAnswerId();
            if (!evaluatedAnswerIds.add(answerId)) {
                throw new IllegalArgumentException("Duplicate evaluation submitted for answerId: " + answerId);
            }
            MockInterviewAnswer target = answerById.get(answerId);
            if (target == null) {
                throw new IllegalArgumentException(
                        "Answer ID " + answerId + " does not belong to interview " + interviewId
                );
            }

            BigDecimal marks = item.getMarksAwarded();
            BigDecimal questionMax = BigDecimal.valueOf(target.getQuestion().getMaxMarks());
            if (marks == null) {
                throw new IllegalArgumentException("Marks awarded is required for answerId: " + answerId);
            }
            if (marks.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Marks awarded cannot be negative for answerId: " + answerId);
            }
            if (marks.compareTo(questionMax) > 0) {
                throw new IllegalArgumentException(
                        "Marks awarded (" + marks + ") exceeds maximum marks (" + questionMax
                                + ") for answerId: " + answerId
                );
            }

            String trimmedFeedback = trimOptional(item.getTrainerFeedback());
            if (trimmedFeedback != null && trimmedFeedback.length() > MAX_QUESTION_FEEDBACK_LENGTH) {
                throw new IllegalArgumentException(
                        "Trainer feedback for answerId " + answerId + " exceeds "
                                + MAX_QUESTION_FEEDBACK_LENGTH + " characters"
                );
            }

            target.setMarksAwarded(marks.setScale(2, RoundingMode.HALF_UP));
            target.setTrainerFeedback(trimmedFeedback);
            target.setEvaluatedAt(evaluatedAt);
            obtainedMarks = obtainedMarks.add(marks);
        }

        if (evaluatedAnswerIds.size() != sessionAnswers.size()) {
            throw new IllegalArgumentException(
                    "All " + sessionAnswers.size() + " interview answers must be evaluated before finalizing"
            );
        }

        String overallFeedback = trimOptional(request.getOverallFeedback());
        if (overallFeedback != null && overallFeedback.length() > MAX_OVERALL_FEEDBACK_LENGTH) {
            throw new IllegalArgumentException(
                    "Overall feedback exceeds " + MAX_OVERALL_FEEDBACK_LENGTH + " characters"
            );
        }

        BigDecimal totalScore = obtainedMarks
                .multiply(HUNDRED)
                .divide(maximumMarks, 2, RoundingMode.HALF_UP);

        if (totalScore.compareTo(BigDecimal.ZERO) < 0 || totalScore.compareTo(HUNDRED) > 0) {
            throw new IllegalArgumentException("Calculated interview score must be between 0 and 100");
        }

        interview.setObtainedMarks(obtainedMarks.setScale(2, RoundingMode.HALF_UP));
        interview.setMaximumMarks(maximumMarks.setScale(2, RoundingMode.HALF_UP));
        interview.setTotalScore(totalScore);
        interview.setOverallFeedback(overallFeedback);
        interview.setStatus(InterviewStatus.EVALUATED);
        interview.setEvaluatedAt(evaluatedAt);

        answerRepository.saveAll(sessionAnswers);
        MockInterview saved = mockInterviewRepository.save(interview);
        return toDetailDto(saved, sessionAnswers);
    }

    private MockInterview findInterviewOrThrow(Long interviewId) {
        return mockInterviewRepository.findById(interviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Mock interview not found with id: " + interviewId));
    }

    private void verifyTrainerOwnership(MockInterview interview, Long trainerId) {
        if (interview.getTrainerId() == null || !interview.getTrainerId().equals(trainerId)) {
            throw new ForbiddenAccessException("You are not authorized to access this mock interview");
        }
    }

    private void validatePositiveId(Long id, String label) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(label + " must be a positive number");
        }
    }

    private String trimOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private TrainerInterviewSummaryItemDto toSummaryItemDto(MockInterview interview) {
        return new TrainerInterviewSummaryItemDto(
                interview.getId(),
                interview.getAssociateId(),
                interview.getTechnology(),
                interview.getStatus(),
                interview.getMaximumMarks(),
                interview.getTotalScore(),
                interview.getSubmittedAt(),
                interview.getEvaluatedAt()
        );
    }

    private MockInterviewDetailDto toDetailDto(MockInterview interview, List<MockInterviewAnswer> answers) {
        List<MockInterviewAnswerDto> answerDtos = answers.stream()
                .map(a -> new MockInterviewAnswerDto(
                        a.getId(),
                        a.getQuestion().getId(),
                        a.getQuestion().getTopic(),
                        a.getQuestion().getDifficulty(),
                        a.getQuestion().getQuestionText(),
                        a.getQuestion().getMaxMarks(),
                        a.getAnswerText(),
                        a.getMarksAwarded(),
                        a.getTrainerFeedback(),
                        a.getSubmittedAt(),
                        a.getEvaluatedAt()
                ))
                .toList();

        return new MockInterviewDetailDto(
                interview.getId(),
                interview.getAssociateId(),
                interview.getTrainerId(),
                interview.getTechnology(),
                interview.getStatus(),
                interview.getObtainedMarks(),
                interview.getMaximumMarks(),
                interview.getTotalScore(),
                interview.getOverallFeedback(),
                interview.getStartedAt(),
                interview.getSubmittedAt(),
                interview.getEvaluatedAt(),
                answerDtos
        );
    }
}
