package com.prepdeploy.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.prepdeploy.dto.AssociateInterviewScoreSummaryDto;
import com.prepdeploy.dto.MockInterviewDetailDto;
import com.prepdeploy.dto.MockInterviewSummaryDto;
import com.prepdeploy.dto.StartMockInterviewRequestDto;
import com.prepdeploy.dto.SubmitAnswerItemDto;
import com.prepdeploy.dto.SubmitMockInterviewRequestDto;
import com.prepdeploy.entity.InterviewQuestion;
import com.prepdeploy.entity.InterviewStatus;
import com.prepdeploy.entity.MockInterview;
import com.prepdeploy.entity.MockInterviewAnswer;
import com.prepdeploy.entity.QuestionDifficulty;
import com.prepdeploy.exception.ForbiddenAccessException;
import com.prepdeploy.exception.InvalidInterviewStateException;
import com.prepdeploy.exception.ResourceNotFoundException;
import com.prepdeploy.repository.InterviewQuestionRepository;
import com.prepdeploy.repository.MockInterviewAnswerRepository;
import com.prepdeploy.repository.MockInterviewRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MockInterviewServiceTest {

    @Mock
    private MockInterviewRepository mockInterviewRepository;

    @Mock
    private MockInterviewAnswerRepository answerRepository;

    @Mock
    private InterviewQuestionRepository questionRepository;

    @InjectMocks
    private MockInterviewService mockInterviewService;

    private InterviewQuestion q1;
    private InterviewQuestion q2;
    private MockInterview interview;
    private MockInterviewAnswer a1;
    private MockInterviewAnswer a2;

    @BeforeEach
    void setUp() {
        q1 = new InterviewQuestion("Java", "Collections", QuestionDifficulty.MEDIUM, "Explain HashMap.", 10, true, 1L);
        q1.setId(101L);
        q2 = new InterviewQuestion("Java", "Streams", QuestionDifficulty.EASY, "What is a Stream?", 5, true, 1L);
        q2.setId(102L);

        interview = new MockInterview(10L, "Java", BigDecimal.valueOf(15));
        interview.setId(1L);
        interview.setStartedAt(LocalDateTime.of(2026, 12, 24, 14, 0));

        a1 = new MockInterviewAnswer(interview, q1);
        a1.setId(1001L);
        a2 = new MockInterviewAnswer(interview, q2);
        a2.setId(1002L);
    }

    @Test
    void startInterview_createsSessionWithActiveQuestionsAndTotalMarks() {
        when(questionRepository.findActiveByFilters("Java", null, null)).thenReturn(List.of(q1, q2));
        when(mockInterviewRepository.save(any(MockInterview.class))).thenAnswer(inv -> {
            MockInterview saved = inv.getArgument(0);
            saved.setId(1L);
            saved.setStartedAt(LocalDateTime.now());
            return saved;
        });

        MockInterviewDetailDto result = mockInterviewService.startInterview(
                10L, new StartMockInterviewRequestDto("Java", 5));

        assertEquals(1L, result.getId());
        assertEquals(InterviewStatus.IN_PROGRESS, result.getStatus());
        assertEquals(BigDecimal.valueOf(15), result.getMaximumMarks());
        assertEquals(2, result.getAnswers().size());
        verify(mockInterviewRepository).save(any(MockInterview.class));
    }

    @Test
    void startInterview_noQuestionsForTechnology_throwsNotFound() {
        when(questionRepository.findActiveByFilters("Rust", null, null)).thenReturn(Collections.emptyList());

        assertThrows(ResourceNotFoundException.class,
                () -> mockInterviewService.startInterview(10L, new StartMockInterviewRequestDto("Rust", 5)));
        verify(mockInterviewRepository, never()).save(any());
    }

    @Test
    void submitInterview_validAnswers_persistsAndSetsSubmittedStatus() {
        when(mockInterviewRepository.findById(1L)).thenReturn(Optional.of(interview));
        when(answerRepository.findByMockInterviewIdOrderByIdAsc(1L)).thenReturn(List.of(a1, a2));
        when(mockInterviewRepository.save(interview)).thenReturn(interview);

        SubmitMockInterviewRequestDto request = new SubmitMockInterviewRequestDto(List.of(
                new SubmitAnswerItemDto(101L, "HashMap uses buckets and hash codes."),
                new SubmitAnswerItemDto(102L, "Stream API enables functional operations on collections.")
        ));

        MockInterviewDetailDto result = mockInterviewService.submitInterview(1L, 10L, request);

        assertEquals(InterviewStatus.SUBMITTED, result.getStatus());
        assertNotNull(result.getSubmittedAt());
        assertEquals("HashMap uses buckets and hash codes.", a1.getAnswerText());
        assertEquals("Stream API enables functional operations on collections.", a2.getAnswerText());
        verify(answerRepository).saveAll(List.of(a1, a2));
        verify(mockInterviewRepository).save(interview);
    }

    @Test
    void submitInterview_wrongOwner_throwsForbidden() {
        when(mockInterviewRepository.findById(1L)).thenReturn(Optional.of(interview));

        SubmitMockInterviewRequestDto request = new SubmitMockInterviewRequestDto(List.of(
                new SubmitAnswerItemDto(101L, "Answer 1")
        ));

        assertThrows(ForbiddenAccessException.class,
                () -> mockInterviewService.submitInterview(1L, 99L, request));
        verify(answerRepository, never()).saveAll(any());
    }

    @Test
    void submitInterview_alreadySubmitted_throwsConflict() {
        interview.setStatus(InterviewStatus.SUBMITTED);
        when(mockInterviewRepository.findById(1L)).thenReturn(Optional.of(interview));

        SubmitMockInterviewRequestDto request = new SubmitMockInterviewRequestDto(List.of(
                new SubmitAnswerItemDto(101L, "Answer 1"),
                new SubmitAnswerItemDto(102L, "Answer 2")
        ));

        assertThrows(InvalidInterviewStateException.class,
                () -> mockInterviewService.submitInterview(1L, 10L, request));
        verify(answerRepository, never()).saveAll(any());
    }

    @Test
    void submitInterview_unknownQuestionId_throwsBadRequest() {
        when(mockInterviewRepository.findById(1L)).thenReturn(Optional.of(interview));
        when(answerRepository.findByMockInterviewIdOrderByIdAsc(1L)).thenReturn(List.of(a1, a2));

        SubmitMockInterviewRequestDto request = new SubmitMockInterviewRequestDto(List.of(
                new SubmitAnswerItemDto(101L, "Valid"),
                new SubmitAnswerItemDto(999L, "Foreign question")
        ));

        assertThrows(IllegalArgumentException.class,
                () -> mockInterviewService.submitInterview(1L, 10L, request));
        verify(mockInterviewRepository, never()).save(any());
    }

    @Test
    void submitInterview_duplicateQuestionId_throwsBadRequest() {
        when(mockInterviewRepository.findById(1L)).thenReturn(Optional.of(interview));
        when(answerRepository.findByMockInterviewIdOrderByIdAsc(1L)).thenReturn(List.of(a1, a2));

        SubmitMockInterviewRequestDto request = new SubmitMockInterviewRequestDto(List.of(
                new SubmitAnswerItemDto(101L, "First"),
                new SubmitAnswerItemDto(101L, "Duplicate")
        ));

        assertThrows(IllegalArgumentException.class,
                () -> mockInterviewService.submitInterview(1L, 10L, request));
    }

    @Test
    void submitInterview_missingAnswerForSessionQuestion_throwsBadRequest() {
        when(mockInterviewRepository.findById(1L)).thenReturn(Optional.of(interview));
        when(answerRepository.findByMockInterviewIdOrderByIdAsc(1L)).thenReturn(List.of(a1, a2));

        SubmitMockInterviewRequestDto request = new SubmitMockInterviewRequestDto(List.of(
                new SubmitAnswerItemDto(101L, "Only answered one question")
        ));

        assertThrows(IllegalArgumentException.class,
                () -> mockInterviewService.submitInterview(1L, 10L, request));
    }

    @Test
    void getInterviewById_wrongOwner_throwsForbidden() {
        when(mockInterviewRepository.findById(1L)).thenReturn(Optional.of(interview));

        assertThrows(ForbiddenAccessException.class,
                () -> mockInterviewService.getInterviewById(1L, 42L));
    }

    @Test
    void getAssociateHistory_returnsSummaries() {
        when(mockInterviewRepository.findByAssociateIdOrderByStartedAtDesc(10L)).thenReturn(List.of(interview));

        List<MockInterviewSummaryDto> history = mockInterviewService.getAssociateHistory(10L);

        assertEquals(1, history.size());
        assertEquals("Java", history.get(0).getTechnology());
        assertEquals(InterviewStatus.IN_PROGRESS, history.get(0).getStatus());
    }

    @Test
    void getAssociateScoreSummary_returnsLatestAndAverage() {
        MockInterview latest = new MockInterview(10L, "Spring Boot", BigDecimal.valueOf(20));
        latest.setStatus(InterviewStatus.EVALUATED);
        latest.setTotalScore(new BigDecimal("90.00"));
        latest.setEvaluatedAt(LocalDateTime.of(2026, 12, 24, 15, 30));

        MockInterview older = new MockInterview(10L, "Java", BigDecimal.valueOf(20));
        older.setStatus(InterviewStatus.EVALUATED);
        older.setTotalScore(new BigDecimal("70.00"));
        older.setEvaluatedAt(LocalDateTime.of(2026, 12, 20, 12, 0));

        when(mockInterviewRepository.findByAssociateIdAndStatusOrderByEvaluatedAtDesc(10L, InterviewStatus.EVALUATED))
                .thenReturn(List.of(latest, older));

        AssociateInterviewScoreSummaryDto summary = mockInterviewService.getAssociateScoreSummary(10L);

        assertEquals(10L, summary.getAssociateId());
        assertEquals(2L, summary.getEvaluatedCount());
        assertEquals(new BigDecimal("90.00"), summary.getLatestScore());
        assertEquals(new BigDecimal("80.00"), summary.getAverageScore());
    }

    @Test
    void getAssociateScoreSummary_noEvaluatedInterviews_returnsZeroAndNullScores() {
        when(mockInterviewRepository.findByAssociateIdAndStatusOrderByEvaluatedAtDesc(10L, InterviewStatus.EVALUATED))
                .thenReturn(Collections.emptyList());

        AssociateInterviewScoreSummaryDto summary = mockInterviewService.getAssociateScoreSummary(10L);

        assertEquals(0L, summary.getEvaluatedCount());
        assertEquals(null, summary.getLatestScore());
        assertEquals(null, summary.getAverageScore());
    }
}
