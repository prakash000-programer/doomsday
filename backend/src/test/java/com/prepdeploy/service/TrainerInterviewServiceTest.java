package com.prepdeploy.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.prepdeploy.dto.AnswerEvaluationItemDto;
import com.prepdeploy.dto.EvaluateMockInterviewRequestDto;
import com.prepdeploy.dto.MockInterviewDetailDto;
import com.prepdeploy.dto.TrainerDashboardSummaryDto;
import com.prepdeploy.dto.TrainerInterviewSummaryItemDto;
import com.prepdeploy.entity.InterviewQuestion;
import com.prepdeploy.entity.InterviewStatus;
import com.prepdeploy.entity.MockInterview;
import com.prepdeploy.entity.MockInterviewAnswer;
import com.prepdeploy.entity.QuestionDifficulty;
import com.prepdeploy.exception.ForbiddenAccessException;
import com.prepdeploy.exception.InvalidInterviewStateException;
import com.prepdeploy.repository.MockInterviewAnswerRepository;
import com.prepdeploy.repository.MockInterviewRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TrainerInterviewServiceTest {

    @Mock
    private MockInterviewRepository mockInterviewRepository;

    @Mock
    private MockInterviewAnswerRepository answerRepository;

    @InjectMocks
    private TrainerInterviewService trainerInterviewService;

    private MockInterview submittedInterview;
    private MockInterviewAnswer answer1;
    private MockInterviewAnswer answer2;

    @BeforeEach
    void setUp() {
        InterviewQuestion question1 = new InterviewQuestion(
                "Java", "Collections", QuestionDifficulty.MEDIUM, "Explain HashMap.", 10, true, 5L
        );
        question1.setId(101L);

        InterviewQuestion question2 = new InterviewQuestion(
                "Java", "Concurrency", QuestionDifficulty.HARD, "Explain synchronized vs ReentrantLock.", 15, true, 5L
        );
        question2.setId(102L);

        submittedInterview = new MockInterview(10L, "Java", BigDecimal.valueOf(25));
        submittedInterview.setId(1L);
        submittedInterview.setTrainerId(5L);
        submittedInterview.setStatus(InterviewStatus.SUBMITTED);
        submittedInterview.setSubmittedAt(LocalDateTime.of(2026, 12, 24, 15, 0));

        answer1 = new MockInterviewAnswer(submittedInterview, question1);
        answer1.setId(201L);
        answer1.setAnswerText("HashMap stores entries in buckets.");

        answer2 = new MockInterviewAnswer(submittedInterview, question2);
        answer2.setId(202L);
        answer2.setAnswerText("ReentrantLock supports fairness and tryLock.");
    }

    @Test
    void getDashboardSummary_returnsCorrectCounts() {
        when(mockInterviewRepository.countByTrainerIdAndStatus(5L, InterviewStatus.SUBMITTED)).thenReturn(3L);
        when(mockInterviewRepository.countByTrainerIdAndStatus(5L, InterviewStatus.UNDER_REVIEW)).thenReturn(1L);
        when(mockInterviewRepository.countByTrainerIdAndStatus(5L, InterviewStatus.EVALUATED)).thenReturn(6L);

        TrainerDashboardSummaryDto summary = trainerInterviewService.getDashboardSummary(5L);

        assertEquals(3L, summary.getSubmittedCount());
        assertEquals(1L, summary.getUnderReviewCount());
        assertEquals(4L, summary.getPendingCount());
        assertEquals(6L, summary.getEvaluatedCount());
        assertEquals(10L, summary.getTotalAssigned());
    }

    @Test
    void getAssignedInterviews_filtersByTrainerAndTechnology() {
        when(mockInterviewRepository.findAssignedForTrainer(5L, InterviewStatus.SUBMITTED, "Java"))
                .thenReturn(List.of(submittedInterview));

        List<TrainerInterviewSummaryItemDto> items =
                trainerInterviewService.getAssignedInterviews(5L, InterviewStatus.SUBMITTED, "  Java ");

        assertEquals(1, items.size());
        assertEquals(10L, items.get(0).getAssociateId());
        assertEquals("Java", items.get(0).getTechnology());
        verify(mockInterviewRepository).findAssignedForTrainer(5L, InterviewStatus.SUBMITTED, "Java");
    }

    @Test
    void getAssignedInterviews_rejectsInProgressStatus() {
        assertThrows(IllegalArgumentException.class,
                () -> trainerInterviewService.getAssignedInterviews(5L, InterviewStatus.IN_PROGRESS, null));
    }

    @Test
    void getAssignedInterviewDetail_unauthorizedTrainer_throwsForbidden() {
        when(mockInterviewRepository.findById(1L)).thenReturn(Optional.of(submittedInterview));

        assertThrows(ForbiddenAccessException.class,
                () -> trainerInterviewService.getAssignedInterviewDetail(1L, 99L));
    }

    @Test
    void getAssignedInterviewDetail_returnsAnswersForAuthorizedTrainer() {
        when(mockInterviewRepository.findById(1L)).thenReturn(Optional.of(submittedInterview));
        when(answerRepository.findByMockInterviewIdOrderByIdAsc(1L)).thenReturn(List.of(answer1, answer2));

        MockInterviewDetailDto detail = trainerInterviewService.getAssignedInterviewDetail(1L, 5L);

        assertEquals(1L, detail.getId());
        assertEquals(2, detail.getAnswers().size());
        assertEquals("HashMap stores entries in buckets.", detail.getAnswers().get(0).getAnswerText());
    }

    @Test
    void startReview_movesSubmittedToUnderReview() {
        when(mockInterviewRepository.findById(1L)).thenReturn(Optional.of(submittedInterview));
        when(mockInterviewRepository.save(submittedInterview)).thenReturn(submittedInterview);
        when(answerRepository.findByMockInterviewIdOrderByIdAsc(1L)).thenReturn(List.of(answer1, answer2));

        MockInterviewDetailDto detail = trainerInterviewService.startReview(1L, 5L);

        assertEquals(InterviewStatus.UNDER_REVIEW, detail.getStatus());
        verify(mockInterviewRepository).save(submittedInterview);
    }

    @Test
    void startReview_nonSubmittedInterview_throwsConflict() {
        submittedInterview.setStatus(InterviewStatus.EVALUATED);
        when(mockInterviewRepository.findById(1L)).thenReturn(Optional.of(submittedInterview));

        assertThrows(InvalidInterviewStateException.class,
                () -> trainerInterviewService.startReview(1L, 5L));
    }

    @Test
    void evaluateInterview_validMarks_calculatesScoreAndPersists() {
        submittedInterview.setStatus(InterviewStatus.UNDER_REVIEW);
        when(mockInterviewRepository.findById(1L)).thenReturn(Optional.of(submittedInterview));
        when(answerRepository.findByMockInterviewIdOrderByIdAsc(1L)).thenReturn(List.of(answer1, answer2));
        when(mockInterviewRepository.save(submittedInterview)).thenReturn(submittedInterview);

        EvaluateMockInterviewRequestDto request = new EvaluateMockInterviewRequestDto(
                List.of(
                        new AnswerEvaluationItemDto(201L, new BigDecimal("8.5"), "Clear explanation of buckets."),
                        new AnswerEvaluationItemDto(202L, new BigDecimal("11.5"), "Mention lock contention.")
                ),
                "  Solid overall Java fundamentals.  "
        );

        MockInterviewDetailDto result = trainerInterviewService.evaluateInterview(1L, 5L, request);

        // (8.5 + 11.5) / (10 + 15) * 100 = 20 / 25 * 100 = 80.00
        assertEquals(InterviewStatus.EVALUATED, result.getStatus());
        assertEquals(new BigDecimal("20.00"), result.getObtainedMarks());
        assertEquals(new BigDecimal("25.00"), result.getMaximumMarks());
        assertEquals(new BigDecimal("80.00"), result.getTotalScore());
        assertEquals("Solid overall Java fundamentals.", result.getOverallFeedback());
        assertNotNull(result.getEvaluatedAt());
        verify(answerRepository).saveAll(List.of(answer1, answer2));
        verify(mockInterviewRepository).save(submittedInterview);
    }

    @Test
    void evaluateInterview_negativeMarks_throwsBadRequest() {
        when(mockInterviewRepository.findById(1L)).thenReturn(Optional.of(submittedInterview));
        when(answerRepository.findByMockInterviewIdOrderByIdAsc(1L)).thenReturn(List.of(answer1, answer2));

        EvaluateMockInterviewRequestDto request = new EvaluateMockInterviewRequestDto(
                List.of(
                        new AnswerEvaluationItemDto(201L, new BigDecimal("-1"), "Invalid"),
                        new AnswerEvaluationItemDto(202L, new BigDecimal("10"), "Ok")
                ),
                "Feedback"
        );

        assertThrows(IllegalArgumentException.class,
                () -> trainerInterviewService.evaluateInterview(1L, 5L, request));
        verify(answerRepository, never()).saveAll(any());
    }

    @Test
    void evaluateInterview_marksExceedMax_throwsBadRequest() {
        when(mockInterviewRepository.findById(1L)).thenReturn(Optional.of(submittedInterview));
        when(answerRepository.findByMockInterviewIdOrderByIdAsc(1L)).thenReturn(List.of(answer1, answer2));

        EvaluateMockInterviewRequestDto request = new EvaluateMockInterviewRequestDto(
                List.of(
                        new AnswerEvaluationItemDto(201L, new BigDecimal("12"), "Too high"),
                        new AnswerEvaluationItemDto(202L, new BigDecimal("10"), "Ok")
                ),
                "Feedback"
        );

        assertThrows(IllegalArgumentException.class,
                () -> trainerInterviewService.evaluateInterview(1L, 5L, request));
        verify(mockInterviewRepository, never()).saveAll(any());
    }

    @Test
    void evaluateInterview_unauthorizedTrainer_throwsForbidden() {
        when(mockInterviewRepository.findById(1L)).thenReturn(Optional.of(submittedInterview));

        EvaluateMockInterviewRequestDto request = new EvaluateMockInterviewRequestDto(
                List.of(new AnswerEvaluationItemDto(201L, new BigDecimal("8"), "Good")),
                "Feedback"
        );

        assertThrows(ForbiddenAccessException.class,
                () -> trainerInterviewService.evaluateInterview(1L, 99L, request));
        verify(answerRepository, never()).saveAll(any());
    }

    @Test
    void evaluateInterview_alreadyEvaluated_throwsConflict() {
        submittedInterview.setStatus(InterviewStatus.EVALUATED);
        when(mockInterviewRepository.findById(1L)).thenReturn(Optional.of(submittedInterview));

        EvaluateMockInterviewRequestDto request = new EvaluateMockInterviewRequestDto(
                List.of(
                        new AnswerEvaluationItemDto(201L, new BigDecimal("8"), "Good"),
                        new AnswerEvaluationItemDto(202L, new BigDecimal("10"), "Good")
                ),
                "Repeat attempt"
        );

        assertThrows(InvalidInterviewStateException.class,
                () -> trainerInterviewService.evaluateInterview(1L, 5L, request));
        verify(answerRepository, never()).saveAll(any());
    }

    @Test
    void evaluateInterview_missingAnswerEvaluation_throwsBadRequest() {
        when(mockInterviewRepository.findById(1L)).thenReturn(Optional.of(submittedInterview));
        when(answerRepository.findByMockInterviewIdOrderByIdAsc(1L)).thenReturn(List.of(answer1, answer2));

        EvaluateMockInterviewRequestDto request = new EvaluateMockInterviewRequestDto(
                List.of(new AnswerEvaluationItemDto(201L, new BigDecimal("8"), "Only one evaluated")),
                "Incomplete"
        );

        assertThrows(IllegalArgumentException.class,
                () -> trainerInterviewService.evaluateInterview(1L, 5L, request));
        verify(answerRepository, never()).saveAll(any());
    }
}
