package com.prepdeploy.service;

import com.prepdeploy.dto.associate.AssociateSkillResponse;
import com.prepdeploy.dto.associate.SkillAnalysisResponse;
import com.prepdeploy.entity.AssociateProfile;
import com.prepdeploy.entity.AssociateSkill;
import com.prepdeploy.exception.AssociateNotFoundException;
import com.prepdeploy.exception.InvalidAssociateRequestException;
import com.prepdeploy.repository.AssociateProfileRepository;
import com.prepdeploy.repository.AssociateSkillRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SkillAnalysisServiceTest {

    @Mock
    private AssociateProfileRepository associateProfileRepository;

    @Mock
    private AssociateSkillRepository associateSkillRepository;

    @Mock
    private AssociateSkillService associateSkillService;

    @Mock
    private AccountRequirementProvider accountRequirementProvider;

    @InjectMocks
    private SkillAnalysisService skillAnalysisService;

    @Test
    void analyzeAssociateSkills_computesGapsRecommendationsAndCoverage() {
        AssociateProfile profile = new AssociateProfile();
        profile.setId(1L);
        profile.setFullName("Meera Iyer");
        profile.setSelectedAccountId(10L);

        AssociateSkill javaSkill = skill(101L, profile, "java", 4);
        AssociateSkill springSkill = skill(102L, profile, "Spring Boot", 3);
        AssociateSkill dockerSkill = skill(103L, profile, "Docker", 1);

        List<AccountRequirementProvider.RequiredSkill> required = List.of(
            new AccountRequirementProvider.RequiredSkill(1L, "Java", 4, true),
            new AccountRequirementProvider.RequiredSkill(2L, "Spring Boot", 4, true),
            new AccountRequirementProvider.RequiredSkill(3L, "Docker", 3, false),
            new AccountRequirementProvider.RequiredSkill(4L, "PostgreSQL", 4, true)
        );

        when(associateProfileRepository.findById(1L)).thenReturn(Optional.of(profile));
        when(accountRequirementProvider.getAccountSummary(10L)).thenReturn(
            Optional.of(new AccountRequirementProvider.AccountSummary(10L, "CloudBank", "Core banking", 75.0))
        );
        when(associateSkillRepository.findByAssociateProfileIdOrderBySkillNameAsc(1L))
            .thenReturn(List.of(javaSkill, springSkill, dockerSkill));
        when(accountRequirementProvider.getRequiredSkills(10L)).thenReturn(required);
        when(associateSkillService.toResponse(any(AssociateSkill.class))).thenAnswer(inv -> {
            AssociateSkill s = inv.getArgument(0);
            AssociateSkillResponse dto = new AssociateSkillResponse();
            dto.setId(s.getId());
            dto.setSkillName(s.getSkillName());
            dto.setProficiencyLevel(s.getProficiencyLevel());
            dto.setProficiencyLabel(ProficiencyScale.labelFor(s.getProficiencyLevel()));
            return dto;
        });

        SkillAnalysisResponse result = skillAnalysisService.analyzeAssociateSkills(1L, null);

        assertEquals(4, result.getTotalRequiredSkills());
        assertEquals(1, result.getSatisfiedSkillsCount());
        assertEquals(2, result.getWeakSkillsCount());
        assertEquals(1, result.getMissingSkillsCount());
        assertEquals(2, result.getCriticalGapsCount());
        assertEquals(25.0, result.getSkillCoveragePercentage());
        assertEquals(3, result.getExistingSkills().size());
        assertEquals("PostgreSQL", result.getMissingSkills().get(0).getSkillName());
        assertEquals(4, result.getMissingSkills().get(0).getGap());
        assertEquals(
            "Beginner-to-advanced learning path recommended.",
            result.getMissingSkills().get(0).getRecommendation()
        );
    }

    @Test
    void analyzeAssociateSkills_handlesZeroRequiredSkillsSafely() {
        AssociateProfile profile = new AssociateProfile();
        profile.setId(2L);
        profile.setFullName("Rohan Verma");
        profile.setSelectedAccountId(12L);

        when(associateProfileRepository.findById(2L)).thenReturn(Optional.of(profile));
        when(accountRequirementProvider.getAccountSummary(12L)).thenReturn(
            Optional.of(new AccountRequirementProvider.AccountSummary(12L, "EmptyAccount", "", 70.0))
        );
        when(associateSkillRepository.findByAssociateProfileIdOrderBySkillNameAsc(2L)).thenReturn(List.of());
        when(accountRequirementProvider.getRequiredSkills(12L)).thenReturn(List.of());

        SkillAnalysisResponse result = skillAnalysisService.analyzeAssociateSkills(2L, null);

        assertEquals(0, result.getTotalRequiredSkills());
        assertEquals(0.0, result.getSkillCoveragePercentage());
    }

    @Test
    void analyzeAssociateSkills_throwsWhenNoAccountSelectedAndNoOverride() {
        AssociateProfile profile = new AssociateProfile();
        profile.setId(3L);
        profile.setSelectedAccountId(null);

        when(associateProfileRepository.findById(3L)).thenReturn(Optional.of(profile));

        assertThrows(
            InvalidAssociateRequestException.class,
            () -> skillAnalysisService.analyzeAssociateSkills(3L, null)
        );
    }

    @Test
    void analyzeAssociateSkills_throwsWhenAssociateNotFound() {
        when(associateProfileRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
            AssociateNotFoundException.class,
            () -> skillAnalysisService.analyzeAssociateSkills(99L, 1L)
        );
    }

    @Test
    void recommendationRules_matchSpecificationThresholds() {
        assertEquals("Skill requirement satisfied.", SkillAnalysisService.recommendationForGap(-1));
        assertEquals("Skill requirement satisfied.", SkillAnalysisService.recommendationForGap(0));
        assertEquals("Intermediate revision recommended.", SkillAnalysisService.recommendationForGap(1));
        assertEquals("Structured practice recommended.", SkillAnalysisService.recommendationForGap(2));
        assertEquals("Beginner-to-advanced learning path recommended.", SkillAnalysisService.recommendationForGap(3));
        assertEquals("Beginner-to-advanced learning path recommended.", SkillAnalysisService.recommendationForGap(5));
    }

    @Test
    void calculateCoveragePercentage_roundsToTwoDecimals() {
        assertEquals(33.33, SkillAnalysisService.calculateCoveragePercentage(1, 3));
        assertEquals(0.0, SkillAnalysisService.calculateCoveragePercentage(0, 0));
    }

    private AssociateSkill skill(Long id, AssociateProfile profile, String name, int level) {
        AssociateSkill s = new AssociateSkill();
        s.setId(id);
        s.setAssociateProfile(profile);
        s.setSkillName(name);
        s.setProficiencyLevel(level);
        s.setYearsOfExperience(BigDecimal.ONE);
        return s;
    }
}
