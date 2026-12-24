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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Business logic for managing technical skills on an associate profile.
 */
@Service
public class AssociateSkillService {

    private final AssociateProfileRepository associateProfileRepository;
    private final AssociateSkillRepository associateSkillRepository;

    public AssociateSkillService(
        AssociateProfileRepository associateProfileRepository,
        AssociateSkillRepository associateSkillRepository
    ) {
        this.associateProfileRepository = associateProfileRepository;
        this.associateSkillRepository = associateSkillRepository;
    }

    @Transactional(readOnly = true)
    public List<AssociateSkillResponse> getSkillsByAssociateId(Long associateId) {
        ensureAssociateExists(associateId);
        return associateSkillRepository.findByAssociateProfileIdOrderBySkillNameAsc(associateId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public AssociateSkillResponse addSkill(Long associateId, AssociateSkillRequest request) {
        AssociateProfile profile = findAssociateOrThrow(associateId);
        String normalizedName = request.getSkillName().trim();

        if (associateSkillRepository.existsByAssociateProfileIdAndSkillNameIgnoreCase(
            associateId, normalizedName
        )) {
            throw new DuplicateAssociateSkillException(
                "Skill '" + normalizedName + "' already exists for associate " + associateId
            );
        }

        AssociateSkill skill = new AssociateSkill();
        skill.setAssociateProfile(profile);
        skill.setSkillName(normalizedName);
        skill.setProficiencyLevel(request.getProficiencyLevel());
        skill.setYearsOfExperience(
            request.getYearsOfExperience() != null ? request.getYearsOfExperience() : BigDecimal.ZERO
        );

        AssociateSkill saved = associateSkillRepository.save(skill);
        return toResponse(saved);
    }

    @Transactional
    public AssociateSkillResponse updateSkill(
        Long associateId,
        Long skillId,
        AssociateSkillRequest request
    ) {
        ensureAssociateExists(associateId);
        AssociateSkill skill = associateSkillRepository
            .findByIdAndAssociateProfileId(skillId, associateId)
            .orElseThrow(() -> new AssociateSkillNotFoundException(
                "Skill " + skillId + " not found for associate " + associateId
            ));

        String normalizedName = request.getSkillName().trim();
        if (associateSkillRepository.existsByAssociateProfileIdAndSkillNameIgnoreCaseAndIdNot(
            associateId, normalizedName, skillId
        )) {
            throw new DuplicateAssociateSkillException(
                "Another skill named '" + normalizedName + "' already exists for associate " + associateId
            );
        }

        skill.setSkillName(normalizedName);
        skill.setProficiencyLevel(request.getProficiencyLevel());
        skill.setYearsOfExperience(
            request.getYearsOfExperience() != null ? request.getYearsOfExperience() : BigDecimal.ZERO
        );

        AssociateSkill updated = associateSkillRepository.save(skill);
        return toResponse(updated);
    }

    @Transactional
    public void removeSkill(Long associateId, Long skillId) {
        ensureAssociateExists(associateId);
        AssociateSkill skill = associateSkillRepository
            .findByIdAndAssociateProfileId(skillId, associateId)
            .orElseThrow(() -> new AssociateSkillNotFoundException(
                "Skill " + skillId + " not found for associate " + associateId
            ));
        associateSkillRepository.delete(skill);
    }

    AssociateSkillResponse toResponse(AssociateSkill skill) {
        AssociateSkillResponse response = new AssociateSkillResponse();
        response.setId(skill.getId());
        response.setAssociateId(skill.getAssociateProfile().getId());
        response.setSkillName(skill.getSkillName());
        response.setProficiencyLevel(skill.getProficiencyLevel());
        response.setProficiencyLabel(ProficiencyScale.labelFor(skill.getProficiencyLevel()));
        response.setYearsOfExperience(skill.getYearsOfExperience());
        response.setCreatedAt(skill.getCreatedAt());
        response.setUpdatedAt(skill.getUpdatedAt());
        return response;
    }

    private AssociateProfile findAssociateOrThrow(Long associateId) {
        return associateProfileRepository.findById(associateId)
            .orElseThrow(() -> new AssociateNotFoundException(
                "Associate profile not found with id: " + associateId
            ));
    }

    private void ensureAssociateExists(Long associateId) {
        if (!associateProfileRepository.existsById(associateId)) {
            throw new AssociateNotFoundException(
                "Associate profile not found with id: " + associateId
            );
        }
    }
}
