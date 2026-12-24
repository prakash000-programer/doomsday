package com.prepdeploy.service;

import com.prepdeploy.dto.associate.AssociateProfileRequest;
import com.prepdeploy.dto.associate.AssociateProfileResponse;
import com.prepdeploy.dto.associate.AssociateProfileUpdateRequest;
import com.prepdeploy.dto.associate.AssociateSkillResponse;
import com.prepdeploy.entity.AssociateProfile;
import com.prepdeploy.entity.EmploymentStatus;
import com.prepdeploy.exception.AccountIntegrationUnavailableException;
import com.prepdeploy.exception.AssociateNotFoundException;
import com.prepdeploy.exception.DuplicateAssociateProfileException;
import com.prepdeploy.exception.InvalidAssociateRequestException;
import com.prepdeploy.repository.AssociateProfileRepository;
import com.prepdeploy.repository.AssociateSkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Business logic for associate profile creation, lookup, updates, account selection, and deletion.
 */
@Service
public class AssociateProfileService {

    private final AssociateProfileRepository associateProfileRepository;
    private final AssociateSkillRepository associateSkillRepository;
    private final AssociateSkillService associateSkillService;
    private final AccountRequirementProvider accountRequirementProvider;

    public AssociateProfileService(
        AssociateProfileRepository associateProfileRepository,
        AssociateSkillRepository associateSkillRepository,
        AssociateSkillService associateSkillService,
        AccountRequirementProvider accountRequirementProvider
    ) {
        this.associateProfileRepository = associateProfileRepository;
        this.associateSkillRepository = associateSkillRepository;
        this.associateSkillService = associateSkillService;
        this.accountRequirementProvider = accountRequirementProvider;
    }

    @Transactional
    public AssociateProfileResponse createProfile(AssociateProfileRequest request) {
        if (associateProfileRepository.existsByUserId(request.getUserId())) {
            throw new DuplicateAssociateProfileException(
                "An associate profile already exists for user id: " + request.getUserId()
            );
        }

        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (associateProfileRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateAssociateProfileException(
                "An associate profile already exists with email: " + normalizedEmail
            );
        }

        if (request.getSelectedAccountId() != null) {
            validateAccountExists(request.getSelectedAccountId());
        }

        AssociateProfile profile = new AssociateProfile();
        profile.setUserId(request.getUserId());
        profile.setSelectedAccountId(request.getSelectedAccountId());
        profile.setFullName(request.getFullName().trim());
        profile.setEmail(normalizedEmail);
        profile.setPhone(trimToNull(request.getPhone()));
        profile.setLocation(trimToNull(request.getLocation()));
        profile.setDesignation(trimToNull(request.getDesignation()));
        profile.setDepartment(trimToNull(request.getDepartment()));
        profile.setEducation(trimToNull(request.getEducation()));
        profile.setExperienceYears(
            request.getExperienceYears() != null ? request.getExperienceYears() : BigDecimal.ZERO
        );
        profile.setEmploymentStatus(
            request.getEmploymentStatus() != null ? request.getEmploymentStatus() : EmploymentStatus.ACTIVE
        );

        AssociateProfile saved = associateProfileRepository.save(profile);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<AssociateProfileResponse> getAllProfiles() {
        return associateProfileRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public AssociateProfileResponse getProfileById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public AssociateProfileResponse getProfileByUserId(Long userId) {
        AssociateProfile profile = associateProfileRepository.findByUserId(userId)
            .orElseThrow(() -> new AssociateNotFoundException(
                "Associate profile not found for user id: " + userId
            ));
        return toResponse(profile);
    }

    @Transactional
    public AssociateProfileResponse updateProfile(Long id, AssociateProfileUpdateRequest request) {
        AssociateProfile profile = findOrThrow(id);

        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (associateProfileRepository.existsByEmailIgnoreCaseAndIdNot(normalizedEmail, id)) {
            throw new DuplicateAssociateProfileException(
                "Another associate profile already uses email: " + normalizedEmail
            );
        }

        if (request.getSelectedAccountId() != null) {
            validateAccountExists(request.getSelectedAccountId());
        }

        profile.setSelectedAccountId(request.getSelectedAccountId());
        profile.setFullName(request.getFullName().trim());
        profile.setEmail(normalizedEmail);
        profile.setPhone(trimToNull(request.getPhone()));
        profile.setLocation(trimToNull(request.getLocation()));
        profile.setDesignation(trimToNull(request.getDesignation()));
        profile.setDepartment(trimToNull(request.getDepartment()));
        profile.setEducation(trimToNull(request.getEducation()));
        profile.setExperienceYears(
            request.getExperienceYears() != null ? request.getExperienceYears() : BigDecimal.ZERO
        );
        profile.setEmploymentStatus(
            request.getEmploymentStatus() != null ? request.getEmploymentStatus() : EmploymentStatus.ACTIVE
        );

        AssociateProfile saved = associateProfileRepository.save(profile);
        return toResponse(saved);
    }

    @Transactional
    public AssociateProfileResponse selectClientAccount(Long id, Long accountId) {
        AssociateProfile profile = findOrThrow(id);
        if (accountId != null) {
            validateAccountExists(accountId);
        }
        profile.setSelectedAccountId(accountId);
        AssociateProfile saved = associateProfileRepository.save(profile);
        return toResponse(saved);
    }

    @Transactional
    public void deleteProfile(Long id) {
        AssociateProfile profile = findOrThrow(id);
        associateProfileRepository.delete(profile);
    }

    private AssociateProfile findOrThrow(Long id) {
        return associateProfileRepository.findById(id)
            .orElseThrow(() -> new AssociateNotFoundException(
                "Associate profile not found with id: " + id
            ));
    }

    private void validateAccountExists(Long accountId) {
        if (!accountRequirementProvider.accountExists(accountId)) {
            throw new InvalidAssociateRequestException(
                "Client account not found with id: " + accountId
            );
        }
    }

    private String resolveAccountName(Long accountId) {
        if (accountId == null) {
            return null;
        }
        try {
            Optional<AccountRequirementProvider.AccountSummary> summary =
                accountRequirementProvider.getAccountSummary(accountId);
            return summary.map(AccountRequirementProvider.AccountSummary::accountName).orElse(null);
        } catch (AccountIntegrationUnavailableException ex) {
            return null;
        }
    }

    private AssociateProfileResponse toResponse(AssociateProfile profile) {
        AssociateProfileResponse response = new AssociateProfileResponse();
        response.setId(profile.getId());
        response.setUserId(profile.getUserId());
        response.setSelectedAccountId(profile.getSelectedAccountId());
        response.setSelectedAccountName(resolveAccountName(profile.getSelectedAccountId()));
        response.setFullName(profile.getFullName());
        response.setEmail(profile.getEmail());
        response.setPhone(profile.getPhone());
        response.setLocation(profile.getLocation());
        response.setDesignation(profile.getDesignation());
        response.setDepartment(profile.getDepartment());
        response.setEducation(profile.getEducation());
        response.setExperienceYears(profile.getExperienceYears());
        response.setEmploymentStatus(profile.getEmploymentStatus());
        response.setCreatedAt(profile.getCreatedAt());
        response.setUpdatedAt(profile.getUpdatedAt());

        List<AssociateSkillResponse> skillResponses = associateSkillRepository
            .findByAssociateProfileIdOrderBySkillNameAsc(profile.getId())
            .stream()
            .map(associateSkillService::toResponse)
            .toList();
        response.setSkills(skillResponses);
        return response;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
