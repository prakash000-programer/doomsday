package com.prepdeploy.service;

import com.prepdeploy.dto.associate.AssociateProfileRequest;
import com.prepdeploy.dto.associate.AssociateProfileResponse;
import com.prepdeploy.dto.associate.AssociateProfileUpdateRequest;
import com.prepdeploy.entity.AssociateProfile;
import com.prepdeploy.entity.EmploymentStatus;
import com.prepdeploy.exception.AccountIntegrationUnavailableException;
import com.prepdeploy.exception.AssociateNotFoundException;
import com.prepdeploy.exception.DuplicateAssociateProfileException;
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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AssociateProfileServiceTest {

    @Mock
    private AssociateProfileRepository associateProfileRepository;

    @Mock
    private AssociateSkillRepository associateSkillRepository;

    @Mock
    private AssociateSkillService associateSkillService;

    @Mock
    private AccountRequirementProvider accountRequirementProvider;

    @InjectMocks
    private AssociateProfileService associateProfileService;

    @Test
    void createProfile_succeedsAndNormalizesEmail() {
        AssociateProfileRequest request = new AssociateProfileRequest();
        request.setUserId(10L);
        request.setSelectedAccountId(2L);
        request.setFullName("  Aarav Sharma ");
        request.setEmail(" Aarav.Sharma@Example.com ");
        request.setPhone("+91 9876543210");
        request.setLocation("Bengaluru");
        request.setDesignation("Java Developer");
        request.setDepartment("Engineering");
        request.setEducation("B.Tech CS");
        request.setExperienceYears(new BigDecimal("2.5"));
        request.setEmploymentStatus(EmploymentStatus.ACTIVE);

        when(associateProfileRepository.existsByUserId(10L)).thenReturn(false);
        when(associateProfileRepository.existsByEmailIgnoreCase("aarav.sharma@example.com")).thenReturn(false);
        when(accountRequirementProvider.accountExists(2L)).thenReturn(true);
        when(accountRequirementProvider.getAccountSummary(2L)).thenReturn(
            Optional.of(new AccountRequirementProvider.AccountSummary(2L, "FinTech Core", "Banking", 75.0))
        );
        when(associateProfileRepository.save(any(AssociateProfile.class))).thenAnswer(inv -> {
            AssociateProfile saved = inv.getArgument(0);
            saved.setId(101L);
            return saved;
        });
        when(associateSkillRepository.findByAssociateProfileIdOrderBySkillNameAsc(101L)).thenReturn(List.of());

        AssociateProfileResponse response = associateProfileService.createProfile(request);

        assertEquals(101L, response.getId());
        assertEquals(10L, response.getUserId());
        assertEquals(2L, response.getSelectedAccountId());
        assertEquals("FinTech Core", response.getSelectedAccountName());
        assertEquals("Aarav Sharma", response.getFullName());
        assertEquals("aarav.sharma@example.com", response.getEmail());
        assertEquals(EmploymentStatus.ACTIVE, response.getEmploymentStatus());
    }

    @Test
    void createProfile_throwsConflictWhenUserAlreadyHasProfile() {
        AssociateProfileRequest request = new AssociateProfileRequest();
        request.setUserId(10L);
        request.setFullName("Aarav");
        request.setEmail("aarav@example.com");

        when(associateProfileRepository.existsByUserId(10L)).thenReturn(true);

        assertThrows(
            DuplicateAssociateProfileException.class,
            () -> associateProfileService.createProfile(request)
        );
        verify(associateProfileRepository, never()).save(any());
    }

    @Test
    void createProfile_throwsConflictWhenEmailAlreadyExists() {
        AssociateProfileRequest request = new AssociateProfileRequest();
        request.setUserId(11L);
        request.setFullName("Aarav");
        request.setEmail("AARAV@example.com");

        when(associateProfileRepository.existsByUserId(11L)).thenReturn(false);
        when(associateProfileRepository.existsByEmailIgnoreCase("aarav@example.com")).thenReturn(true);

        assertThrows(
            DuplicateAssociateProfileException.class,
            () -> associateProfileService.createProfile(request)
        );
        verify(associateProfileRepository, never()).save(any());
    }

    @Test
    void createProfile_throwsBadRequestWhenSelectedAccountMissing() {
        AssociateProfileRequest request = new AssociateProfileRequest();
        request.setUserId(12L);
        request.setSelectedAccountId(999L);
        request.setFullName("Aarav");
        request.setEmail("aarav12@example.com");

        when(associateProfileRepository.existsByUserId(12L)).thenReturn(false);
        when(associateProfileRepository.existsByEmailIgnoreCase("aarav12@example.com")).thenReturn(false);
        when(accountRequirementProvider.accountExists(999L)).thenReturn(false);

        assertThrows(
            InvalidAssociateRequestException.class,
            () -> associateProfileService.createProfile(request)
        );
        verify(associateProfileRepository, never()).save(any());
    }

    @Test
    void getProfileById_handlesUnconfiguredAccountProviderGracefully() {
        AssociateProfile profile = new AssociateProfile();
        profile.setId(5L);
        profile.setUserId(20L);
        profile.setSelectedAccountId(3L);
        profile.setFullName("Diya Rao");
        profile.setEmail("diya@example.com");
        profile.setEmploymentStatus(EmploymentStatus.BENCH);

        when(associateProfileRepository.findById(5L)).thenReturn(Optional.of(profile));
        when(accountRequirementProvider.getAccountSummary(3L))
            .thenThrow(new AccountIntegrationUnavailableException("Not wired yet"));
        when(associateSkillRepository.findByAssociateProfileIdOrderBySkillNameAsc(5L)).thenReturn(List.of());

        AssociateProfileResponse response = associateProfileService.getProfileById(5L);

        assertEquals(5L, response.getId());
        assertEquals(3L, response.getSelectedAccountId());
        assertNull(response.getSelectedAccountName());
    }

    @Test
    void getProfileById_throwsNotFoundWhenMissing() {
        when(associateProfileRepository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(AssociateNotFoundException.class, () -> associateProfileService.getProfileById(404L));
    }

    @Test
    void updateProfile_updatesFieldsWithoutModifyingUserId() {
        AssociateProfile existing = new AssociateProfile();
        existing.setId(7L);
        existing.setUserId(77L);
        existing.setFullName("Old Name");
        existing.setEmail("old@example.com");
        existing.setEmploymentStatus(EmploymentStatus.BENCH);

        AssociateProfileUpdateRequest updateRequest = new AssociateProfileUpdateRequest();
        updateRequest.setFullName("New Name");
        updateRequest.setEmail("new@example.com");
        updateRequest.setDesignation("Backend Engineer");
        updateRequest.setExperienceYears(new BigDecimal("4.0"));
        updateRequest.setEmploymentStatus(EmploymentStatus.IN_TRAINING);

        when(associateProfileRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(associateProfileRepository.existsByEmailIgnoreCaseAndIdNot("new@example.com", 7L)).thenReturn(false);
        when(associateProfileRepository.save(any(AssociateProfile.class))).thenAnswer(inv -> inv.getArgument(0));
        when(associateSkillRepository.findByAssociateProfileIdOrderBySkillNameAsc(7L)).thenReturn(List.of());

        AssociateProfileResponse updated = associateProfileService.updateProfile(7L, updateRequest);

        assertEquals(77L, updated.getUserId());
        assertEquals("New Name", updated.getFullName());
        assertEquals("new@example.com", updated.getEmail());
        assertEquals(EmploymentStatus.IN_TRAINING, updated.getEmploymentStatus());
    }

    @Test
    void selectClientAccount_clearsSelectionWhenNullProvided() {
        AssociateProfile existing = new AssociateProfile();
        existing.setId(8L);
        existing.setUserId(88L);
        existing.setSelectedAccountId(4L);
        existing.setFullName("Kiran Nair");
        existing.setEmail("kiran@example.com");

        when(associateProfileRepository.findById(8L)).thenReturn(Optional.of(existing));
        when(associateProfileRepository.save(any(AssociateProfile.class))).thenAnswer(inv -> inv.getArgument(0));
        when(associateSkillRepository.findByAssociateProfileIdOrderBySkillNameAsc(8L)).thenReturn(List.of());

        AssociateProfileResponse response = associateProfileService.selectClientAccount(8L, null);
        assertNull(response.getSelectedAccountId());
    }

    @Test
    void deleteProfile_deletesExistingProfile() {
        AssociateProfile existing = new AssociateProfile();
        existing.setId(9L);
        when(associateProfileRepository.findById(9L)).thenReturn(Optional.of(existing));

        associateProfileService.deleteProfile(9L);

        verify(associateProfileRepository).delete(existing);
    }
}
