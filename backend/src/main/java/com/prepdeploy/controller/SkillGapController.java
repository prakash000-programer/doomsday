package com.prepdeploy.controller;

import com.prepdeploy.dto.SkillGapOptionsResponse;
import com.prepdeploy.dto.SkillGapResponse;
import com.prepdeploy.dto.WeakTopicsResponse;
import com.prepdeploy.service.SkillGapService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/skill-gaps")
public class SkillGapController {

    private final SkillGapService skillGapService;

    public SkillGapController(SkillGapService skillGapService) {
        this.skillGapService = skillGapService;
    }

    /**
     * Names for the pickers in the frontend. Temporary: once Members 1 and 2 publish their own
     * account and associate lists, the frontend can call those instead.
     */
    @GetMapping("/options")
    public SkillGapOptionsResponse getOptions() {
        return skillGapService.getOptions();
    }

    @GetMapping("/{associateId}/{accountId}")
    public SkillGapResponse getSkillGaps(@PathVariable Long associateId, @PathVariable Long accountId) {
        return skillGapService.analyze(associateId, accountId);
    }

    /** Integration endpoint for Member 4. */
    @GetMapping("/{associateId}/{accountId}/weak-topics")
    public WeakTopicsResponse getWeakTopics(@PathVariable Long associateId, @PathVariable Long accountId) {
        return skillGapService.getWeakTopics(associateId, accountId);
    }
}
