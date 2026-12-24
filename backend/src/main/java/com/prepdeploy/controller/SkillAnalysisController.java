package com.prepdeploy.controller;

import com.prepdeploy.dto.associate.AssociateApiResponse;
import com.prepdeploy.dto.associate.SkillAnalysisResponse;
import com.prepdeploy.service.SkillAnalysisService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoint for comparing an associate's skills with client account requirements.
 */
@RestController
@RequestMapping("/api/v1/associates/{associateId}/skill-analysis")
public class SkillAnalysisController {

    private final SkillAnalysisService skillAnalysisService;

    public SkillAnalysisController(SkillAnalysisService skillAnalysisService) {
        this.skillAnalysisService = skillAnalysisService;
    }

    @GetMapping
    public ResponseEntity<AssociateApiResponse<SkillAnalysisResponse>> analyzeSkills(
        @PathVariable Long associateId,
        @RequestParam(required = false) Long accountId
    ) {
        SkillAnalysisResponse analysis = skillAnalysisService.analyzeAssociateSkills(associateId, accountId);
        return ResponseEntity.ok(
            AssociateApiResponse.ok("Skill gap analysis completed successfully.", analysis)
        );
    }
}
