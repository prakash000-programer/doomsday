package com.prepdeploy.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.prepdeploy.dto.InterviewQuestionRequestDto;
import com.prepdeploy.dto.InterviewQuestionResponseDto;
import com.prepdeploy.dto.QuestionStatusUpdateRequestDto;
import com.prepdeploy.entity.QuestionDifficulty;
import com.prepdeploy.exception.InterviewModuleExceptionHandler;
import com.prepdeploy.exception.ResourceNotFoundException;
import com.prepdeploy.service.InterviewQuestionService;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(InterviewQuestionController.class)
@Import(InterviewModuleExceptionHandler.class)
class InterviewQuestionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private InterviewQuestionService questionService;

    @Test
    void getAvailableTechnologies_returnsOkList() throws Exception {
        when(questionService.getAvailableTechnologies())
                .thenReturn(List.of("Java", "PostgreSQL", "Spring Boot"));

        mockMvc.perform(get("/api/v1/interview-questions/technologies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("Java"))
                .andExpect(jsonPath("$[1]").value("PostgreSQL"))
                .andExpect(jsonPath("$[2]").value("Spring Boot"));
    }

    @Test
    void getActiveQuestions_withFilters_returnsMatchingQuestions() throws Exception {
        InterviewQuestionResponseDto dto = new InterviewQuestionResponseDto(
                1L,
                "Java",
                "Collections",
                QuestionDifficulty.MEDIUM,
                "How does HashMap handle collisions?",
                10,
                true,
                LocalDateTime.of(2026, 12, 1, 10, 0)
        );
        when(questionService.getActiveQuestions("Java", "Collections", QuestionDifficulty.MEDIUM))
                .thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/interview-questions")
                        .param("technology", "Java")
                        .param("topic", "Collections")
                        .param("difficulty", "MEDIUM"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].technology").value("Java"))
                .andExpect(jsonPath("$[0].difficulty").value("MEDIUM"));
    }

    @Test
    void getActiveQuestions_emptyResult_returnsEmptyArray() throws Exception {
        when(questionService.getActiveQuestions("Docker", null, null))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/v1/interview-questions")
                        .param("technology", "Docker"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getActiveQuestions_invalidDifficulty_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/interview-questions")
                        .param("difficulty", "IMPOSSIBLE"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void createQuestion_validRequest_returnsCreated() throws Exception {
        InterviewQuestionRequestDto request = new InterviewQuestionRequestDto(
                "PostgreSQL",
                "Indexing",
                QuestionDifficulty.HARD,
                "When would you choose a GIN index over a B-Tree index?",
                15,
                true
        );
        InterviewQuestionResponseDto response = new InterviewQuestionResponseDto(
                5L,
                "PostgreSQL",
                "Indexing",
                QuestionDifficulty.HARD,
                "When would you choose a GIN index over a B-Tree index?",
                15,
                true,
                LocalDateTime.now()
        );
        when(questionService.createQuestion(any(InterviewQuestionRequestDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/interview-questions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.technology").value("PostgreSQL"));
    }

    @Test
    void createQuestion_invalidPayload_returnsBadRequest() throws Exception {
        InterviewQuestionRequestDto invalidRequest = new InterviewQuestionRequestDto(
                "",
                "",
                null,
                "",
                0,
                true
        );

        mockMvc.perform(post("/api/v1/interview-questions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.technology").exists())
                .andExpect(jsonPath("$.fieldErrors.maxMarks").exists());
    }

    @Test
    void updateQuestion_notFound_returns404() throws Exception {
        InterviewQuestionRequestDto request = new InterviewQuestionRequestDto(
                "SQL",
                "Normalization",
                QuestionDifficulty.MEDIUM,
                "Explain 3NF with an example.",
                10,
                true
        );
        when(questionService.updateQuestion(eq(404L), any(InterviewQuestionRequestDto.class)))
                .thenThrow(new ResourceNotFoundException("Interview question not found with id: 404"));

        mockMvc.perform(put("/api/v1/interview-questions/404")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void updateQuestionStatus_validRequest_returnsOk() throws Exception {
        QuestionStatusUpdateRequestDto request = new QuestionStatusUpdateRequestDto(false);
        InterviewQuestionResponseDto response = new InterviewQuestionResponseDto(
                1L,
                "Java",
                "Collections",
                QuestionDifficulty.MEDIUM,
                "How does HashMap handle collisions?",
                10,
                false,
                LocalDateTime.now()
        );
        when(questionService.updateQuestionStatus(1L, false)).thenReturn(response);

        mockMvc.perform(patch("/api/v1/interview-questions/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
    }
}
