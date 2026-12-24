package com.prepdeploy.dto;

import java.util.List;

public record SkillGapResponse(
        Long associateId,
        String associateName,
        Long accountId,
        String accountName,
        int totalSkills,
        int skillsMet,
        List<SkillGapItemResponse> skillGaps) {
}
