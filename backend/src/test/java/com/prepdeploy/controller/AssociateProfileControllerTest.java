package com.prepdeploy.controller;

import com.prepdeploy.dto.associate.AssociateProfileResponse;
import com.prepdeploy.dto.associate.AssociateSkillResponse;
import com.prepdeploy.dto.associate.SkillAnalysisResponse;
import com.prepdeploy.entity.EmploymentStatus;
import com.prepdeploy.exception.AccountIntegrationUnavailableException;
import com.prepdeploy.exception.AssociateExceptionHandler;
import com.prepdeploy.exception.AssociateNotFoundException;
import com.prepdeploy.exception.DuplicateAssociateProfileException;
import com.prepdeploy.service.AssociateProfileService;
import com.prepdeploy.service.AssociateSkillService;
import com.prepdeploy.service.SkillAnalysisService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AssociateProfileControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AssociateProfileService associateProfileService;

    @Mock
    private AssociateSkillService associateSkillService;

    @Mock
    private SkillAnalysisService skillAnalysisService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                new AssociateProfileController(associateProfileService),
                new AssociateSkillController(associateSkillService),
                new SkillAnalysisController(skillAnalysisService)
            )
            .setControllerAdvice(new AssociateExceptionHandler())
            .build();
    }

    @Test
    void createProfile_returnsCreatedEnvelope() throws Exception {
        AssociateProfileResponse response = new AssociateProfileResponse();
        response.setId(1L);
        response.setUserId(10L);
        response.setFullName("Ananya Patel");
        response.setEmail("ananya@example.com");
        response.setEmploymentStatus(EmploymentStatus.ACTIVE);

        when(associateProfileService.createProfile(any())).thenReturn(response);

        String json = """
            {
              "userId": 10,
              "fullName": "Ananya Patel",
              "email": "ananya@example.com",
              "experienceYears": 2.0,
              "employmentStatus": "ACTIVE"
            }
            """;

        mockMvc.perform(post("/api/v1/associates")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.id").value(1))
            .andExpect(jsonPath("$.data.fullName").value("Ananya Patel"));
    }

    @Test
    void createProfile_returnsBadRequestOnValidationFailure() throws Exception {
        String invalidJson = """
            {
              "userId": null,
              "fullName": "",
              "email": "not-an-email"
            }
            """;

        mockMvc.perform(post("/api/v1/associates")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.fieldErrors.fullName").exists())
            .andExpect(jsonPath("$.fieldErrors.email").exists());
    }

    @Test
    void createProfile_returnsConflictOnDuplicateProfile() throws Exception {
        when(associateProfileService.createProfile(any()))
            .thenThrow(new DuplicateAssociateProfileException("Duplicate user"));

        String json = """
            {
              "userId": 10,
              "fullName": "Ananya Patel",
              "email": "ananya@example.com"
            }
            """;

        mockMvc.perform(post("/api/v1/associates")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void getProfileById_returnsNotFoundWhenMissing() throws Exception {
        when(associateProfileService.getProfileById(999L))
            .thenThrow(new AssociateNotFoundException("Associate not found"));

        mockMvc.perform(get("/api/v1/associates/999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void selectClientAccount_acceptsEmptyBodyToClearAccount() throws Exception {
        AssociateProfileResponse response = new AssociateProfileResponse();
        response.setId(1L);
        response.setSelectedAccountId(null);

        when(associateProfileService.selectClientAccount(1L, null)).thenReturn(response);

        mockMvc.perform(put("/api/v1/associates/1/account"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.selectedAccountId").value(nullValue()));
    }

    @Test
    void addSkill_returnsCreatedSkill() throws Exception {
        AssociateSkillResponse skill = new AssociateSkillResponse();
        skill.setId(5L);
        skill.setAssociateId(1L);
        skill.setSkillName("React");
        skill.setProficiencyLevel(4);
        skill.setProficiencyLabel("Advanced");
        skill.setYearsOfExperience(new BigDecimal("2.0"));

        when(associateSkillService.addSkill(eq(1L), any())).thenReturn(skill);

        String json = """
            {
              "skillName": "React",
              "proficiencyLevel": 4,
              "yearsOfExperience": 2.0
            }
            """;

        mockMvc.perform(post("/api/v1/associates/1/skills")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.proficiencyLabel").value("Advanced"));
    }

    @Test
    void analyzeSkills_returnsServiceUnavailableWhenAccountProviderNotWired() throws Exception {
        when(skillAnalysisService.analyzeAssociateSkills(1L, 3L))
            .thenThrow(new AccountIntegrationUnavailableException("Member 1 bean missing"));

        mockMvc.perform(get("/api/v1/associates/1/skill-analysis").param("accountId", "3"))
            .andExpect(status().isServiceUnavailable())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.status").value(503));
    }

    @Test
    void analyzeSkills_returnsComparisonSummary() throws Exception {
        SkillAnalysisResponse analysis = new SkillAnalysisResponse();
        analysis.setAssociateId(1L);
        analysis.setAccountId(3L);
        analysis.setAccountName("RetailPlus");
        analysis.setTotalRequiredSkills(2);
        analysis.setSatisfiedSkillsCount(1);
        analysis.setSkillCoveragePercentage(50.0);
        analysis.setSkills(List.of());

        when(skillAnalysisService.analyzeAssociateSkills(1L, 3L)).thenReturn(analysis);

        mockMvc.perform(get("/api/v1/associates/1/skill-analysis").param("accountId", "3"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.accountName").value("RetailPlus"))
            .andExpect(jsonPath("$.data.skillCoveragePercentage").value(50.0));
    }
}
