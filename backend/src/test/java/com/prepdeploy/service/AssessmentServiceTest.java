package com.prepdeploy.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.prepdeploy.dto.AnswerRequest;
import com.prepdeploy.dto.AssessmentResultResponse;
import com.prepdeploy.dto.CreateAssessmentRequest;
import com.prepdeploy.dto.SubmitAssessmentRequest;
import com.prepdeploy.entity.AnswerOption;
import com.prepdeploy.entity.Assessment;
import com.prepdeploy.entity.AssessmentQuestion;
import com.prepdeploy.entity.RecommendationCategory;
import com.prepdeploy.exception.ConflictException;
import com.prepdeploy.exception.ResourceNotFoundException;
import com.prepdeploy.integration.NamedReference;
import com.prepdeploy.integration.SharedDataGateway;
import com.prepdeploy.repository.AssessmentQuestionRepository;
import com.prepdeploy.repository.AssessmentRepository;
import com.prepdeploy.repository.AssessmentResultRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AssessmentServiceTest {

    @Mock
    private AssessmentRepository assessmentRepository;
    @Mock
    private AssessmentQuestionRepository questionRepository;
    @Mock
    private AssessmentResultRepository resultRepository;
    @Mock
    private SharedDataGateway sharedData;

    private AssessmentService assessmentService;
    private final Assessment assessment = new Assessment("Core Java", null, 20);

    @BeforeEach
    void setUp() {
        assessmentService = new AssessmentService(assessmentRepository, questionRepository, resultRepository,
                new AssessmentScoringService(), sharedData);
    }

    @Test
    @DisplayName("A submission is scored and saved with its topic results")
    void submitStoresResult() {
        when(assessmentRepository.findById(1L)).thenReturn(Optional.of(assessment));
        when(sharedData.findAssociate(101L)).thenReturn(Optional.of(new NamedReference(101L, "Priya")));
        when(questionRepository.findByAssessmentIdOrderById(1L)).thenReturn(List.of(question()));
        when(resultRepository.save(any())).thenAnswer(call -> call.getArgument(0));

        AssessmentResultResponse result = assessmentService.submitAssessment(1L,
                new SubmitAssessmentRequest(101L, List.of(new AnswerRequest(7L, AnswerOption.C))));

        assertThat(result.scorePercentage()).isEqualByComparingTo("100");
        assertThat(result.associateId()).isEqualTo(101L);
        assertThat(result.topicResults()).singleElement()
                .satisfies(topic -> assertThat(topic.recommendation())
                        .isEqualTo(RecommendationCategory.ADVANCED_EXERCISES));
        verify(resultRepository).save(any());
    }

    @Test
    @DisplayName("Submitting to a missing assessment is reported and nothing is saved")
    void missingAssessment() {
        when(assessmentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> assessmentService.submitAssessment(99L,
                new SubmitAssessmentRequest(101L, List.of())))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Assessment 99 was not found");
        verify(resultRepository, never()).save(any());
    }

    @Test
    @DisplayName("An assessment without questions cannot be submitted")
    void assessmentWithoutQuestions() {
        when(assessmentRepository.findById(1L)).thenReturn(Optional.of(assessment));
        when(sharedData.findAssociate(101L)).thenReturn(Optional.of(new NamedReference(101L, "Priya")));
        when(questionRepository.findByAssessmentIdOrderById(1L)).thenReturn(List.of());

        assertThatThrownBy(() -> assessmentService.submitAssessment(1L,
                new SubmitAssessmentRequest(101L, List.of())))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    @DisplayName("Assessment titles must be unique")
    void duplicateTitle() {
        when(assessmentRepository.existsByTitleIgnoreCase("Core Java")).thenReturn(true);

        assertThatThrownBy(() -> assessmentService.createAssessment(
                new CreateAssessmentRequest(" Core Java ", null, 20)))
                .isInstanceOf(ConflictException.class);
    }

    private AssessmentQuestion question() {
        AssessmentQuestion question = new AssessmentQuestion();
        question.setId(7L);
        question.setTechnology("Java");
        question.setTopic("OOP");
        question.setMarks(2);
        question.setCorrectAnswer(AnswerOption.C);
        return question;
    }
}
