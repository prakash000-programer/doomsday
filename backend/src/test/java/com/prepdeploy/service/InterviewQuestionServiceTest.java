package com.prepdeploy.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.prepdeploy.dto.InterviewQuestionRequestDto;
import com.prepdeploy.dto.InterviewQuestionResponseDto;
import com.prepdeploy.entity.InterviewQuestion;
import com.prepdeploy.entity.QuestionDifficulty;
import com.prepdeploy.exception.ResourceNotFoundException;
import com.prepdeploy.repository.InterviewQuestionRepository;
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
class InterviewQuestionServiceTest {

    @Mock
    private InterviewQuestionRepository questionRepository;

    @InjectMocks
    private InterviewQuestionService questionService;

    private InterviewQuestion javaQuestion;
    private InterviewQuestion sqlQuestion;

    @BeforeEach
    void setUp() {
        javaQuestion = new InterviewQuestion(
                "Java",
                "Collections",
                QuestionDifficulty.MEDIUM,
                "Explain the difference between HashMap and ConcurrentHashMap.",
                10,
                true,
                1L
        );
        javaQuestion.setId(1L);
        javaQuestion.setCreatedAt(LocalDateTime.of(2026, 12, 1, 10, 0));

        sqlQuestion = new InterviewQuestion(
                "SQL",
                "Joins",
                QuestionDifficulty.EASY,
                "What is the difference between INNER JOIN and LEFT JOIN?",
                5,
                true,
                1L
        );
        sqlQuestion.setId(2L);
        sqlQuestion.setCreatedAt(LocalDateTime.of(2026, 12, 2, 11, 0));
    }

    @Test
    void getAvailableTechnologies_returnsActiveTechnologies() {
        when(questionRepository.findDistinctActiveTechnologies())
                .thenReturn(List.of("Docker", "Java", "PostgreSQL", "SQL"));

        List<String> technologies = questionService.getAvailableTechnologies();

        assertEquals(4, technologies.size());
        assertEquals("Java", technologies.get(1));
        verify(questionRepository).findDistinctActiveTechnologies();
    }

    @Test
    void getActiveQuestions_noFilters_returnsAllActiveQuestions() {
        when(questionRepository.findActiveByFilters(null, null, null))
                .thenReturn(List.of(javaQuestion, sqlQuestion));

        List<InterviewQuestionResponseDto> result = questionService.getActiveQuestions(null, null, null);

        assertEquals(2, result.size());
        assertEquals("Java", result.get(0).getTechnology());
        assertEquals("SQL", result.get(1).getTechnology());
        verify(questionRepository).findActiveByFilters(null, null, null);
    }

    @Test
    void getActiveQuestions_filterByTechnology_trimsAndFilters() {
        when(questionRepository.findActiveByFilters("Java", null, null))
                .thenReturn(List.of(javaQuestion));

        List<InterviewQuestionResponseDto> result = questionService.getActiveQuestions("  Java  ", "   ", null);

        assertEquals(1, result.size());
        assertEquals("Collections", result.get(0).getTopic());
        verify(questionRepository).findActiveByFilters("Java", null, null);
    }

    @Test
    void getActiveQuestions_filterByDifficultyAndTopic_returnsMatchingQuestions() {
        when(questionRepository.findActiveByFilters("Java", "Collections", QuestionDifficulty.MEDIUM))
                .thenReturn(List.of(javaQuestion));

        List<InterviewQuestionResponseDto> result =
                questionService.getActiveQuestions("Java", "Collections", QuestionDifficulty.MEDIUM);

        assertEquals(1, result.size());
        assertEquals(QuestionDifficulty.MEDIUM, result.get(0).getDifficulty());
        assertEquals(10, result.get(0).getMaxMarks());
    }

    @Test
    void getActiveQuestions_emptyResult_returnsEmptyList() {
        when(questionRepository.findActiveByFilters("Docker", null, QuestionDifficulty.HARD))
                .thenReturn(Collections.emptyList());

        List<InterviewQuestionResponseDto> result =
                questionService.getActiveQuestions("Docker", null, QuestionDifficulty.HARD);

        assertTrue(result.isEmpty());
    }

    @Test
    void createQuestion_validRequest_savesAndReturnsDto() {
        InterviewQuestionRequestDto request = new InterviewQuestionRequestDto(
                " Spring Boot ",
                " REST APIs ",
                QuestionDifficulty.MEDIUM,
                " What is the purpose of @RestControllerAdvice? ",
                10,
                true
        );

        InterviewQuestion saved = new InterviewQuestion(
                "Spring Boot",
                "REST APIs",
                QuestionDifficulty.MEDIUM,
                "What is the purpose of @RestControllerAdvice?",
                10,
                true,
                null
        );
        saved.setId(3L);
        saved.setCreatedAt(LocalDateTime.now());

        when(questionRepository.save(any(InterviewQuestion.class))).thenReturn(saved);

        InterviewQuestionResponseDto response = questionService.createQuestion(request);

        assertNotNull(response);
        assertEquals(3L, response.getId());
        assertEquals("Spring Boot", response.getTechnology());
        assertEquals("REST APIs", response.getTopic());
        verify(questionRepository).save(any(InterviewQuestion.class));
    }

    @Test
    void createQuestion_invalidMaxMarks_throwsIllegalArgumentException() {
        InterviewQuestionRequestDto request = new InterviewQuestionRequestDto(
                "PostgreSQL",
                "Indexing",
                QuestionDifficulty.HARD,
                "Explain B-Tree vs GIN indexes.",
                0,
                true
        );

        assertThrows(IllegalArgumentException.class, () -> questionService.createQuestion(request));
        verify(questionRepository, never()).save(any());
    }

    @Test
    void createQuestion_blankTechnology_throwsIllegalArgumentException() {
        InterviewQuestionRequestDto request = new InterviewQuestionRequestDto(
                "   ",
                "Trees",
                QuestionDifficulty.EASY,
                "What is a binary search tree?",
                5,
                true
        );

        assertThrows(IllegalArgumentException.class, () -> questionService.createQuestion(request));
        verify(questionRepository, never()).save(any());
    }

    @Test
    void updateQuestion_notFound_throwsResourceNotFoundException() {
        InterviewQuestionRequestDto request = new InterviewQuestionRequestDto(
                "Docker",
                "Containers",
                QuestionDifficulty.EASY,
                "What is a Docker image?",
                5,
                true
        );
        when(questionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> questionService.updateQuestion(99L, request));
    }

    @Test
    void updateQuestionStatus_deactivatesQuestion() {
        when(questionRepository.findById(1L)).thenReturn(Optional.of(javaQuestion));
        when(questionRepository.save(javaQuestion)).thenReturn(javaQuestion);

        InterviewQuestionResponseDto response = questionService.updateQuestionStatus(1L, false);

        assertFalse(response.getActive());
        verify(questionRepository).save(javaQuestion);
    }

    @Test
    void getQuestionById_invalidId_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> questionService.getQuestionById(0L));
        verify(questionRepository, never()).findById(any());
    }
}
