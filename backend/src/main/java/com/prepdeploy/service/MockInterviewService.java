package com.prepdeploy.service;

import com.prepdeploy.dto.AssociateInterviewScoreSummaryDto;
import com.prepdeploy.dto.MockInterviewAnswerDto;
import com.prepdeploy.dto.MockInterviewDetailDto;
import com.prepdeploy.dto.MockInterviewSummaryDto;
import com.prepdeploy.dto.StartMockInterviewRequestDto;
import com.prepdeploy.dto.SubmitAnswerItemDto;
import com.prepdeploy.dto.SubmitMockInterviewRequestDto;
import com.prepdeploy.entity.InterviewQuestion;
import com.prepdeploy.entity.InterviewStatus;
import com.prepdeploy.entity.MockInterview;
import com.prepdeploy.entity.MockInterviewAnswer;
import com.prepdeploy.exception.ForbiddenAccessException;
import com.prepdeploy.exception.InvalidInterviewStateException;
import com.prepdeploy.exception.ResourceNotFoundException;
import com.prepdeploy.repository.InterviewQuestionRepository;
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
public class MockInterviewService {

    private static final int DEFAULT_QUESTION_COUNT = 5;
    private static final int MAX_QUESTION_COUNT = 20;
    private static final int MAX_ANSWER_LENGTH = 5000;

    private final MockInterviewRepository mockInterviewRepository;
    private final MockInterviewAnswerRepository answerRepository;
    private final InterviewQuestionRepository questionRepository;

    public MockInterviewService(MockInterviewRepository mockInterviewRepository,
                                MockInterviewAnswerRepository answerRepository,
                                InterviewQuestionRepository questionRepository) {
        this.mockInterviewRepository = mockInterviewRepository;
        this.answerRepository = answerRepository;
        this.questionRepository = questionRepository;
    }

    @Transactional
    public MockInterviewDetailDto startInterview(Long associateId, StartMockInterviewRequestDto request) {
        validatePositiveId(associateId, "Associate ID");
        if (request == null || request.getTechnology() == null || request.getTechnology().isBlank()) {
            throw new IllegalArgumentException("Technology is required");
        }

        String technology = request.getTechnology().trim();
        int requestedCount = request.getQuestionCount() != null ? request.getQuestionCount() : DEFAULT_QUESTION_COUNT;
        if (requestedCount < 1 || requestedCount > MAX_QUESTION_COUNT) {
            throw new IllegalArgumentException("Question count must be between 1 and " + MAX_QUESTION_COUNT);
        }

        List<InterviewQuestion> availableQuestions =
                questionRepository.findActiveByFilters(technology, null, null);
        if (availableQuestions.isEmpty()) {
            throw new ResourceNotFoundException("No active interview questions found for technology: " + technology);
        }

        List<InterviewQuestion> selectedQuestions = availableQuestions.stream()
                .limit(requestedCount)
                .toList();

        BigDecimal maximumMarks = selectedQuestions.stream()
                .map(q -> BigDecimal.valueOf(q.getMaxMarks()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        MockInterview interview = new MockInterview(associateId, technology, maximumMarks);
        for (InterviewQuestion question : selectedQuestions) {
            interview.addAnswer(new MockInterviewAnswer(interview, question));
        }

        MockInterview saved = mockInterviewRepository.save(interview);
        return toDetailDto(saved, saved.getAnswers());
    }

    @Transactional(readOnly = true)
    public MockInterviewDetailDto getInterviewById(Long interviewId, Long associateId) {
        validatePositiveId(interviewId, "Interview ID");
        validatePositiveId(associateId, "Associate ID");

        MockInterview interview = findInterviewOrThrow(interviewId);
        verifyAssociateOwnership(interview, associateId);

        List<MockInterviewAnswer> answers = answerRepository.findByMockInterviewIdOrderByIdAsc(interviewId);
        return toDetailDto(interview, answers);
    }

    @Transactional
    public MockInterviewDetailDto submitInterview(Long interviewId,
                                                  Long associateId,
                                                  SubmitMockInterviewRequestDto request) {
        validatePositiveId(interviewId, "Interview ID");
        validatePositiveId(associateId, "Associate ID");
        if (request == null || request.getAnswers() == null || request.getAnswers().isEmpty()) {
            throw new IllegalArgumentException("At least one answer must be submitted");
        }

        MockInterview interview = findInterviewOrThrow(interviewId);
        verifyAssociateOwnership(interview, associateId);

        if (interview.getStatus() != InterviewStatus.IN_PROGRESS) {
            throw new InvalidInterviewStateException(
                    "Interview " + interviewId + " cannot be submitted because its status is " + interview.getStatus()
            );
        }

        List<MockInterviewAnswer> sessionAnswers = answerRepository.findByMockInterviewIdOrderByIdAsc(interviewId);
        Map<Long, MockInterviewAnswer> answerByQuestionId = new HashMap<>();
        for (MockInterviewAnswer answer : sessionAnswers) {
            answerByQuestionId.put(answer.getQuestion().getId(), answer);
        }

        Set<Long> submittedQuestionIds = new HashSet<>();
        LocalDateTime submittedAt = LocalDateTime.now();

        for (SubmitAnswerItemDto item : request.getAnswers()) {
            if (item == null || item.getQuestionId() == null) {
                throw new IllegalArgumentException("Each answer must include a valid questionId");
            }
            Long questionId = item.getQuestionId();
            if (!submittedQuestionIds.add(questionId)) {
                throw new IllegalArgumentException("Duplicate answer submitted for questionId: " + questionId);
            }
            MockInterviewAnswer target = answerByQuestionId.get(questionId);
            if (target == null) {
                throw new IllegalArgumentException(
                        "Question ID " + questionId + " does not belong to interview " + interviewId
                );
            }
            if (item.getAnswerText() == null || item.getAnswerText().isBlank()) {
                throw new IllegalArgumentException("Answer text is required for questionId: " + questionId);
            }
            String trimmedAnswer = item.getAnswerText().trim();
            if (trimmedAnswer.length() > MAX_ANSWER_LENGTH) {
                throw new IllegalArgumentException(
                        "Answer text for questionId " + questionId + " exceeds " + MAX_ANSWER_LENGTH + " characters"
                );
            }
            target.setAnswerText(trimmedAnswer);
            target.setSubmittedAt(submittedAt);
        }

        if (submittedQuestionIds.size() != sessionAnswers.size()) {
            throw new IllegalArgumentException(
                    "All " + sessionAnswers.size() + " interview questions must be answered before submission"
            );
        }

        interview.setStatus(InterviewStatus.SUBMITTED);
        interview.setSubmittedAt(submittedAt);

        answerRepository.saveAll(sessionAnswers);
        MockInterview saved = mockInterviewRepository.save(interview);
        return toDetailDto(saved, sessionAnswers);
    }

    @Transactional(readOnly = true)
    public List<MockInterviewSummaryDto> getAssociateHistory(Long associateId) {
        validatePositiveId(associateId, "Associate ID");
        return mockInterviewRepository.findByAssociateIdOrderByStartedAtDesc(associateId)
                .stream()
                .map(this::toSummaryDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public AssociateInterviewScoreSummaryDto getAssociateScoreSummary(Long associateId) {
        validatePositiveId(associateId, "Associate ID");
        List<MockInterview> evaluated = mockInterviewRepository
                .findByAssociateIdAndStatusOrderByEvaluatedAtDesc(associateId, InterviewStatus.EVALUATED);

        if (evaluated.isEmpty()) {
            return new AssociateInterviewScoreSummaryDto(associateId, 0L, null, null);
        }

        BigDecimal latestScore = evaluated.get(0).getTotalScore();
        BigDecimal sum = BigDecimal.ZERO;
        long countWithScore = 0L;
        for (MockInterview interview : evaluated) {
            if (interview.getTotalScore() != null) {
                sum = sum.add(interview.getTotalScore());
                countWithScore++;
            }
        }

        BigDecimal averageScore = countWithScore > 0
                ? sum.divide(BigDecimal.valueOf(countWithScore), 2, RoundingMode.HALF_UP)
                : null;

        return new AssociateInterviewScoreSummaryDto(
                associateId,
                evaluated.size(),
                latestScore != null ? latestScore.setScale(2, RoundingMode.HALF_UP) : null,
                averageScore
        );
    }

    private MockInterview findInterviewOrThrow(Long interviewId) {
        return mockInterviewRepository.findById(interviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Mock interview not found with id: " + interviewId));
    }

    private void verifyAssociateOwnership(MockInterview interview, Long associateId) {
        if (!interview.getAssociateId().equals(associateId)) {
            throw new ForbiddenAccessException("You do not have permission to access this mock interview");
        }
    }

    private void validatePositiveId(Long id, String label) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(label + " must be a positive number");
        }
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

    private MockInterviewSummaryDto toSummaryDto(MockInterview interview) {
        return new MockInterviewSummaryDto(
                interview.getId(),
                interview.getTechnology(),
                interview.getStatus(),
                interview.getMaximumMarks(),
                interview.getTotalScore(),
                interview.getStartedAt(),
                interview.getSubmittedAt(),
                interview.getEvaluatedAt()
        );
    }
}
