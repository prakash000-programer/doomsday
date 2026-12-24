package com.prepdeploy.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.prepdeploy.dto.AnswerEvaluationItemDto;
import com.prepdeploy.dto.EvaluateMockInterviewRequestDto;
import com.prepdeploy.dto.MockInterviewAnswerDto;
import com.prepdeploy.dto.MockInterviewDetailDto;
import com.prepdeploy.dto.TrainerDashboardSummaryDto;
import com.prepdeploy.dto.TrainerInterviewSummaryItemDto;
import com.prepdeploy.entity.InterviewStatus;
import com.prepdeploy.entity.QuestionDifficulty;
import com.prepdeploy.exception.ForbiddenAccessException;
import com.prepdeploy.exception.InterviewModuleExceptionHandler;
import com.prepdeploy.exception.InvalidInterviewStateException;
import com.prepdeploy.service.TrainerInterviewService;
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

@WebMvcTest(TrainerInterviewController.class)
@Import(InterviewModuleExceptionHandler.class)
class TrainerInterviewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TrainerInterviewService trainerInterviewService;

    @Test
    void getSummary_returnsCounts() throws Exception {
        when(trainerInterviewService.getDashboardSummary(5L))
                .thenReturn(new TrainerDashboardSummaryDto(2L, 1L, 4L));

        mockMvc.perform(get("/api/v1/trainer/mock-interviews/summary")
                        .header("X-Trainer-Id", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pendingCount").value(3))
                .andExpect(jsonPath("$.evaluatedCount").value(4))
                .andExpect(jsonPath("$.totalAssigned").value(7));
    }

    @Test
    void getAssignedInterviews_returnsList() throws Exception {
        TrainerInterviewSummaryItemDto item = new TrainerInterviewSummaryItemDto(
                1L, 10L, "Spring Boot", InterviewStatus.SUBMITTED,
                BigDecimal.valueOf(20), null, LocalDateTime.now(), null
        );
        when(trainerInterviewService.getAssignedInterviews(5L, InterviewStatus.SUBMITTED, null))
                .thenReturn(List.of(item));

        mockMvc.perform(get("/api/v1/trainer/mock-interviews")
                        .header("X-Trainer-Id", "5")
                        .param("status", "SUBMITTED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].associateId").value(10))
                .andExpect(jsonPath("$[0].technology").value("Spring Boot"));
    }

    @Test
    void getAssignedInterviewDetail_unauthorizedTrainer_returnsForbidden() throws Exception {
        when(trainerInterviewService.getAssignedInterviewDetail(1L, 99L))
                .thenThrow(new ForbiddenAccessException("You are not authorized to access this mock interview"));

        mockMvc.perform(get("/api/v1/trainer/mock-interviews/1")
                        .header("X-Trainer-Id", "99"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void startReview_returnsUpdatedInterview() throws Exception {
        MockInterviewDetailDto detail = new MockInterviewDetailDto(
                1L, 10L, 5L, "Java", InterviewStatus.UNDER_REVIEW,
                null, BigDecimal.valueOf(10), null, null,
                LocalDateTime.now(), LocalDateTime.now(), null,
                List.of(new MockInterviewAnswerDto(
                        100L, 101L, "Collections", QuestionDifficulty.MEDIUM,
                        "Explain HashMap.", 10, "Uses hash buckets.", null, null, LocalDateTime.now(), null
                ))
        );
        when(trainerInterviewService.startReview(1L, 5L)).thenReturn(detail);

        mockMvc.perform(patch("/api/v1/trainer/mock-interviews/1/start-review")
                        .header("X-Trainer-Id", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UNDER_REVIEW"))
                .andExpect(jsonPath("$.answers[0].answerText").value("Uses hash buckets."));
    }

    @Test
    void evaluateInterview_validRequest_returnsEvaluatedInterview() throws Exception {
        EvaluateMockInterviewRequestDto request = new EvaluateMockInterviewRequestDto(
                List.of(new AnswerEvaluationItemDto(100L, new BigDecimal("8.5"), "Well explained.")),
                "Good performance overall."
        );
        MockInterviewDetailDto response = new MockInterviewDetailDto(
                1L, 10L, 5L, "Java", InterviewStatus.EVALUATED,
                new BigDecimal("8.50"), new BigDecimal("10.00"), new BigDecimal("85.00"),
                "Good performance overall.", LocalDateTime.now(), LocalDateTime.now(), LocalDateTime.now(),
                List.of(new MockInterviewAnswerDto(
                        100L, 101L, "Collections", QuestionDifficulty.MEDIUM,
                        "Explain HashMap.", 10, "Uses hash buckets.",
                        new BigDecimal("8.50"), "Well explained.", LocalDateTime.now(), LocalDateTime.now()
                ))
        );
        when(trainerInterviewService.evaluateInterview(eq(1L), eq(5L), any(EvaluateMockInterviewRequestDto.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/trainer/mock-interviews/1/evaluate")
                        .header("X-Trainer-Id", "5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EVALUATED"))
                .andExpect(jsonPath("$.totalScore").value(85.0));
    }

    @Test
    void evaluateInterview_negativeMarks_returnsBadRequest() throws Exception {
        EvaluateMockInterviewRequestDto request = new EvaluateMockInterviewRequestDto(
                List.of(new AnswerEvaluationItemDto(100L, new BigDecimal("-2.0"), "Invalid")),
                "Invalid"
        );

        mockMvc.perform(post("/api/v1/trainer/mock-interviews/1/evaluate")
                        .header("X-Trainer-Id", "5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void evaluateInterview_alreadyEvaluated_returnsConflict() throws Exception {
        EvaluateMockInterviewRequestDto request = new EvaluateMockInterviewRequestDto(
                List.of(new AnswerEvaluationItemDto(100L, new BigDecimal("8.0"), "Ok")),
                "Duplicate"
        );
        when(trainerInterviewService.evaluateInterview(eq(1L), eq(5L), any(EvaluateMockInterviewRequestDto.class)))
                .thenThrow(new InvalidInterviewStateException("Interview 1 has already been evaluated"));

        mockMvc.perform(post("/api/v1/trainer/mock-interviews/1/evaluate")
                        .header("X-Trainer-Id", "5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }
}
