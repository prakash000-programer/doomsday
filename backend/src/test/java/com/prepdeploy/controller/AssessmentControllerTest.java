package com.prepdeploy.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.prepdeploy.dto.QuestionResponse;
import com.prepdeploy.entity.AnswerOption;
import com.prepdeploy.entity.Assessment;
import com.prepdeploy.entity.AssessmentQuestion;
import com.prepdeploy.entity.DifficultyLevel;
import com.prepdeploy.exception.ResourceNotFoundException;
import com.prepdeploy.service.AssessmentService;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Checks the HTTP layer only: status codes, validation and error format. No database needed. */
@WebMvcTest(AssessmentController.class)
class AssessmentControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private AssessmentService assessmentService;

    @Test
    @DisplayName("The question API never exposes the correct answer")
    void correctAnswerIsNotExposed() throws Exception {
        AssessmentQuestion question = new AssessmentQuestion();
        question.setId(1L);
        question.setAssessment(new Assessment("Core Java", null, 20));
        question.setQuestionText("Which keyword inherits a class?");
        question.setCorrectAnswer(AnswerOption.C);
        question.setDifficultyLevel(DifficultyLevel.EASY);
        when(assessmentService.getQuestions(1L)).thenReturn(List.of(QuestionResponse.from(question)));

        mockMvc.perform(get("/api/v1/assessments/1/questions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].questionId").value(1))
                .andExpect(content().string(not(containsString("correctAnswer"))));
    }

    @Test
    @DisplayName("A missing assessment returns 404 in the shared error format")
    void missingAssessment() throws Exception {
        when(assessmentService.submitAssessment(eq(99L), any()))
                .thenThrow(new ResourceNotFoundException("Assessment", 99L));

        submit(99, "{\"associateId\":101,\"answers\":[]}")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Assessment 99 was not found"));
    }

    @Test
    @DisplayName("Missing fields return 400 and name the fields")
    void missingFields() throws Exception {
        submit(1, "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.associateId").exists())
                .andExpect(jsonPath("$.fieldErrors.answers").exists());
        verifyNoInteractions(assessmentService);
    }

    @Test
    @DisplayName("An option other than A to D returns 400 with a helpful message")
    void invalidOption() throws Exception {
        submit(1, "{\"associateId\":101,\"answers\":[{\"questionId\":1,\"selectedAnswer\":\"E\"}]}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "'E' is not a valid value for selectedAnswer. Use one of [A, B, C, D]"));
    }

    @Test
    @DisplayName("Wrong id type, wrong method and unknown URL give 400, 405 and 404")
    void frameworkErrors() throws Exception {
        mockMvc.perform(get("/api/v1/assessments/abc")).andExpect(status().isBadRequest());
        mockMvc.perform(delete("/api/v1/assessments")).andExpect(status().isMethodNotAllowed());
        mockMvc.perform(get("/api/v1/unknown")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.path").value("/api/v1/unknown"));
    }

    private ResultActions submit(long assessmentId, String json)
            throws Exception {
        return mockMvc.perform(post("/api/v1/assessments/{id}/submit", assessmentId)
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
