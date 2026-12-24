package com.prepdeploy.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.prepdeploy.dto.AssociateInterviewScoreSummaryDto;
import com.prepdeploy.dto.MockInterviewAnswerDto;
import com.prepdeploy.dto.MockInterviewDetailDto;
import com.prepdeploy.dto.StartMockInterviewRequestDto;
import com.prepdeploy.dto.SubmitAnswerItemDto;
import com.prepdeploy.dto.SubmitMockInterviewRequestDto;
import com.prepdeploy.entity.InterviewStatus;
import com.prepdeploy.entity.QuestionDifficulty;
import com.prepdeploy.exception.ForbiddenAccessException;
import com.prepdeploy.exception.InterviewModuleExceptionHandler;
import com.prepdeploy.exception.InvalidInterviewStateException;
import com.prepdeploy.service.MockInterviewService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(MockInterviewController.class)
@Import(InterviewModuleExceptionHandler.class)
class MockInterviewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MockInterviewService mockInterviewService;

    @Test
    void startInterview_validRequest_returnsCreated() throws Exception {
        MockInterviewDetailDto response = new MockInterviewDetailDto(
                1L, 10L, null, "Java", InterviewStatus.IN_PROGRESS,
                null, BigDecimal.valueOf(10), null, null,
                LocalDateTime.now(), null, null,
                List.of(new MockInterviewAnswerDto(
                        100L, 101L, "Collections", QuestionDifficulty.MEDIUM,
                        "Explain HashMap.", 10, null, null, null, null, null
                ))
        );
        when(mockInterviewService.startInterview(eq(10L), any(StartMockInterviewRequestDto.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/mock-interviews")
                        .header("X-Associate-Id", "10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new StartMockInterviewRequestDto("Java", 5))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.answers[0].questionId").value(101));
    }

    @Test
    void startInterview_missingAssociateHeader_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/mock-interviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new StartMockInterviewRequestDto("Java", 5))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Missing required header: X-Associate-Id"));
    }

    @Test
    void submitInterview_alreadySubmitted_returnsConflict() throws Exception {
        SubmitMockInterviewRequestDto request = new SubmitMockInterviewRequestDto(
                List.of(new SubmitAnswerItemDto(101L, "Duplicate submit"))
        );
        when(mockInterviewService.submitInterview(eq(1L), eq(10L), any(SubmitMockInterviewRequestDto.class)))
                .thenThrow(new InvalidInterviewStateException("Interview 1 cannot be submitted because its status is SUBMITTED"));

        mockMvc.perform(post("/api/v1/mock-interviews/1/submit")
                        .header("X-Associate-Id", "10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void getInterviewById_wrongOwner_returnsForbidden() throws Exception {
        when(mockInterviewService.getInterviewById(1L, 99L))
                .thenThrow(new ForbiddenAccessException("You do not have permission to access this mock interview"));

        mockMvc.perform(get("/api/v1/mock-interviews/1")
                        .header("X-Associate-Id", "99"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void submitInterview_blankAnswer_returnsValidationError() throws Exception {
        SubmitMockInterviewRequestDto request = new SubmitMockInterviewRequestDto(
                List.of(new SubmitAnswerItemDto(101L, "   "))
        );

        mockMvc.perform(post("/api/v1/mock-interviews/1/submit")
                        .header("X-Associate-Id", "10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void getScoreSummary_returnsReadinessSummary() throws Exception {
        when(mockInterviewService.getAssociateScoreSummary(10L))
                .thenReturn(new AssociateInterviewScoreSummaryDto(
                        10L, 2L, new BigDecimal("88.50"), new BigDecimal("82.25")
                ));

        mockMvc.perform(get("/api/v1/mock-interviews/associates/10/score-summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.associateId").value(10))
                .andExpect(jsonPath("$.evaluatedCount").value(2))
                .andExpect(jsonPath("$.latestScore").value(88.5))
                .andExpect(jsonPath("$.averageScore").value(82.25));
    }
}
