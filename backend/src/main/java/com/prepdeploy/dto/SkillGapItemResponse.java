package com.prepdeploy.dto;

/** Comparison for one required skill. A currentLevel of 0 means no level is recorded. */
public record SkillGapItemResponse(
        String skillName,
        int requiredLevel,
        int currentLevel,
        int skillGap,
        SkillGapCategory category) {
}
