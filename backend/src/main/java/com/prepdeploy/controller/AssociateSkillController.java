package com.prepdeploy.controller;

import com.prepdeploy.dto.associate.AssociateApiResponse;
import com.prepdeploy.dto.associate.AssociateSkillRequest;
import com.prepdeploy.dto.associate.AssociateSkillResponse;
import com.prepdeploy.service.AssociateSkillService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST endpoints for managing technical skills attached to an associate profile.
 */
@RestController
@RequestMapping("/api/v1/associates/{associateId}/skills")
public class AssociateSkillController {

    private final AssociateSkillService associateSkillService;

    public AssociateSkillController(AssociateSkillService associateSkillService) {
        this.associateSkillService = associateSkillService;
    }

    @GetMapping
    public ResponseEntity<AssociateApiResponse<List<AssociateSkillResponse>>> getSkills(
        @PathVariable Long associateId
    ) {
        List<AssociateSkillResponse> skills = associateSkillService.getSkillsByAssociateId(associateId);
        return ResponseEntity.ok(
            AssociateApiResponse.ok("Associate skills retrieved successfully.", skills)
        );
    }

    @PostMapping
    public ResponseEntity<AssociateApiResponse<AssociateSkillResponse>> addSkill(
        @PathVariable Long associateId,
        @Valid @RequestBody AssociateSkillRequest request
    ) {
        AssociateSkillResponse created = associateSkillService.addSkill(associateId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(AssociateApiResponse.ok("Associate skill added successfully.", created));
    }

    @PutMapping("/{skillId}")
    public ResponseEntity<AssociateApiResponse<AssociateSkillResponse>> updateSkill(
        @PathVariable Long associateId,
        @PathVariable Long skillId,
        @Valid @RequestBody AssociateSkillRequest request
    ) {
        AssociateSkillResponse updated = associateSkillService.updateSkill(associateId, skillId, request);
        return ResponseEntity.ok(
            AssociateApiResponse.ok("Associate skill updated successfully.", updated)
        );
    }

    @DeleteMapping("/{skillId}")
    public ResponseEntity<AssociateApiResponse<Void>> removeSkill(
        @PathVariable Long associateId,
        @PathVariable Long skillId
    ) {
        associateSkillService.removeSkill(associateId, skillId);
        return ResponseEntity.ok(
            AssociateApiResponse.ok("Associate skill removed successfully.", null)
        );
    }
}
