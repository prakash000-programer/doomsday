package com.prepdeploy.service;

import com.prepdeploy.dto.associate.AssociateSkillRequest;
import com.prepdeploy.dto.associate.AssociateSkillResponse;
import com.prepdeploy.entity.AssociateProfile;
import com.prepdeploy.entity.AssociateSkill;
import com.prepdeploy.exception.AssociateNotFoundException;
import com.prepdeploy.exception.AssociateSkillNotFoundException;
import com.prepdeploy.exception.DuplicateAssociateSkillException;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AssociateSkillServiceTest {

    @Mock
    private AssociateProfileRepository associateProfileRepository;

    @Mock
    private AssociateSkillRepository associateSkillRepository;

    @InjectMocks
    private AssociateSkillService associateSkillService;

    @Test
    void getSkillsByAssociateId_returnsOrderedSkillsWithLabels() {
        AssociateProfile profile = new AssociateProfile();
        profile.setId(1L);

        AssociateSkill skill = new AssociateSkill();
        skill.setId(11L);
        skill.setAssociateProfile(profile);
        skill.setSkillName("PostgreSQL");
        skill.setProficiencyLevel(4);
        skill.setYearsOfExperience(new BigDecimal("3.0"));

        when(associateProfileRepository.existsById(1L)).thenReturn(true);
        when(associateSkillRepository.findByAssociateProfileIdOrderBySkillNameAsc(1L))
            .thenReturn(List.of(skill));

        List<AssociateSkillResponse> skills = associateSkillService.getSkillsByAssociateId(1L);

        assertEquals(1, skills.size());
        assertEquals("PostgreSQL", skills.get(0).getSkillName());
        assertEquals(4, skills.get(0).getProficiencyLevel());
        assertEquals("Advanced", skills.get(0).getProficiencyLabel());
    }

    @Test
    void addSkill_succeedsAndTrimsName() {
        AssociateProfile profile = new AssociateProfile();
        profile.setId(2L);

        AssociateSkillRequest request = new AssociateSkillRequest("  Spring Boot  ", 5, new BigDecimal("4.5"));

        when(associateProfileRepository.findById(2L)).thenReturn(Optional.of(profile));
        when(associateSkillRepository.existsByAssociateProfileIdAndSkillNameIgnoreCase(2L, "Spring Boot"))
            .thenReturn(false);
        when(associateSkillRepository.save(any(AssociateSkill.class))).thenAnswer(inv -> {
            AssociateSkill saved = inv.getArgument(0);
            saved.setId(21L);
            return saved;
        });

        AssociateSkillResponse created = associateSkillService.addSkill(2L, request);

        assertEquals(21L, created.getId());
        assertEquals("Spring Boot", created.getSkillName());
        assertEquals(5, created.getProficiencyLevel());
        assertEquals("Expert", created.getProficiencyLabel());
    }

    @Test
    void addSkill_throwsConflictOnCaseInsensitiveDuplicate() {
        AssociateProfile profile = new AssociateProfile();
        profile.setId(2L);
        AssociateSkillRequest request = new AssociateSkillRequest("java", 3, BigDecimal.ONE);

        when(associateProfileRepository.findById(2L)).thenReturn(Optional.of(profile));
        when(associateSkillRepository.existsByAssociateProfileIdAndSkillNameIgnoreCase(2L, "java"))
            .thenReturn(true);

        assertThrows(
            DuplicateAssociateSkillException.class,
            () -> associateSkillService.addSkill(2L, request)
        );
        verify(associateSkillRepository, never()).save(any());
    }

    @Test
    void updateSkill_updatesProficiencyAndExperience() {
        AssociateProfile profile = new AssociateProfile();
        profile.setId(3L);

        AssociateSkill existing = new AssociateSkill();
        existing.setId(31L);
        existing.setAssociateProfile(profile);
        existing.setSkillName("Docker");
        existing.setProficiencyLevel(2);
        existing.setYearsOfExperience(BigDecimal.ONE);

        AssociateSkillRequest request = new AssociateSkillRequest("Docker", 4, new BigDecimal("2.5"));

        when(associateProfileRepository.existsById(3L)).thenReturn(true);
        when(associateSkillRepository.findByIdAndAssociateProfileId(31L, 3L))
            .thenReturn(Optional.of(existing));
        when(associateSkillRepository.existsByAssociateProfileIdAndSkillNameIgnoreCaseAndIdNot(3L, "Docker", 31L))
            .thenReturn(false);
        when(associateSkillRepository.save(any(AssociateSkill.class))).thenAnswer(inv -> inv.getArgument(0));

        AssociateSkillResponse updated = associateSkillService.updateSkill(3L, 31L, request);

        assertEquals(4, updated.getProficiencyLevel());
        assertEquals("Advanced", updated.getProficiencyLabel());
        assertEquals(new BigDecimal("2.5"), updated.getYearsOfExperience());
    }

    @Test
    void removeSkill_throwsNotFoundWhenSkillMissingForAssociate() {
        when(associateProfileRepository.existsById(4L)).thenReturn(true);
        when(associateSkillRepository.findByIdAndAssociateProfileId(99L, 4L))
            .thenReturn(Optional.empty());

        assertThrows(
            AssociateSkillNotFoundException.class,
            () -> associateSkillService.removeSkill(4L, 99L)
        );
        verify(associateSkillRepository, never()).delete(any());
    }

    @Test
    void getSkillsByAssociateId_throwsNotFoundWhenAssociateMissing() {
        when(associateProfileRepository.existsById(404L)).thenReturn(false);
        assertThrows(
            AssociateNotFoundException.class,
            () -> associateSkillService.getSkillsByAssociateId(404L)
        );
    }
}
