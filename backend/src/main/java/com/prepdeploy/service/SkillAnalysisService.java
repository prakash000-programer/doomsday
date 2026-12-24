package com.prepdeploy.service;

import com.prepdeploy.dto.associate.AssociateSkillResponse;
import com.prepdeploy.dto.associate.SkillAnalysisResponse;
import com.prepdeploy.dto.associate.SkillGapItemResponse;
import com.prepdeploy.entity.AssociateProfile;
import com.prepdeploy.entity.AssociateSkill;
import com.prepdeploy.exception.AssociateNotFoundException;
import com.prepdeploy.exception.InvalidAssociateRequestException;
import com.prepdeploy.repository.AssociateProfileRepository;
import com.prepdeploy.repository.AssociateSkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Compares an associate's existing skills against a client account's required skills.
 *
 * <p>Gap formula: {@code gap = requiredLevel - currentLevel} (missing skill uses 0).</p>
 * <ul>
 *   <li>{@code gap <= 0}: Skill requirement satisfied.</li>
 *   <li>{@code gap == 1}: Intermediate revision recommended.</li>
 *   <li>{@code gap == 2}: Structured practice recommended.</li>
 *   <li>{@code gap >= 3}: Beginner-to-advanced learning path recommended.</li>
 * </ul>
 */
@Service
public class SkillAnalysisService {

    public static final String STATUS_SATISFIED = "SATISFIED";
    public static final String STATUS_WEAK = "WEAK";
    public static final String STATUS_MISSING = "MISSING";

    private final AssociateProfileRepository associateProfileRepository;
    private final AssociateSkillRepository associateSkillRepository;
    private final AssociateSkillService associateSkillService;
    private final AccountRequirementProvider accountRequirementProvider;

    public SkillAnalysisService(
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

    @Transactional(readOnly = true)
    public SkillAnalysisResponse analyzeAssociateSkills(Long associateId, Long accountIdOverride) {
        AssociateProfile profile = associateProfileRepository.findById(associateId)
            .orElseThrow(() -> new AssociateNotFoundException(
                "Associate profile not found with id: " + associateId
            ));

        Long targetAccountId = accountIdOverride != null ? accountIdOverride : profile.getSelectedAccountId();
        if (targetAccountId == null) {
            throw new InvalidAssociateRequestException(
                "No client account selected for associate " + associateId
                    + ". Select a client account or provide the accountId query parameter."
            );
        }

        AccountRequirementProvider.AccountSummary accountSummary = accountRequirementProvider
            .getAccountSummary(targetAccountId)
            .orElseThrow(() -> new InvalidAssociateRequestException(
                "Client account not found with id: " + targetAccountId
            ));

        List<AssociateSkill> associateSkills =
            associateSkillRepository.findByAssociateProfileIdOrderBySkillNameAsc(associateId);
        List<AccountRequirementProvider.RequiredSkill> requiredSkills =
            accountRequirementProvider.getRequiredSkills(targetAccountId);

        Map<String, AssociateSkill> skillLookup = new HashMap<>();
        for (AssociateSkill skill : associateSkills) {
            skillLookup.put(normalizeSkillKey(skill.getSkillName()), skill);
        }

        List<SkillGapItemResponse> comparedItems = new ArrayList<>();
        List<SkillGapItemResponse> missingItems = new ArrayList<>();
        List<SkillGapItemResponse> criticalGaps = new ArrayList<>();
        int satisfiedCount = 0;
        int weakCount = 0;

        List<AccountRequirementProvider.RequiredSkill> sortedRequirements = requiredSkills.stream()
            .sorted(Comparator
                .comparing(AccountRequirementProvider.RequiredSkill::critical).reversed()
                .thenComparing(AccountRequirementProvider.RequiredSkill::skillName, String.CASE_INSENSITIVE_ORDER))
            .toList();

        for (AccountRequirementProvider.RequiredSkill req : sortedRequirements) {
            AssociateSkill existing = skillLookup.get(normalizeSkillKey(req.skillName()));
            int currentLevel = existing != null ? existing.getProficiencyLevel() : 0;
            int requiredLevel = req.requiredLevel();
            int gap = requiredLevel - currentLevel;

            String status;
            if (gap <= 0) {
                status = STATUS_SATISFIED;
                satisfiedCount++;
            } else if (currentLevel == 0) {
                status = STATUS_MISSING;
            } else {
                status = STATUS_WEAK;
                weakCount++;
            }

            SkillGapItemResponse item = new SkillGapItemResponse(
                req.skillName(),
                requiredLevel,
                ProficiencyScale.labelFor(requiredLevel),
                currentLevel,
                ProficiencyScale.labelFor(currentLevel),
                gap,
                req.critical(),
                status,
                recommendationForGap(gap)
            );
            comparedItems.add(item);

            if (STATUS_MISSING.equals(status)) {
                missingItems.add(item);
            }
            if (req.critical() && gap > 0) {
                criticalGaps.add(item);
            }
        }

        int totalRequired = sortedRequirements.size();
        double coveragePercentage = calculateCoveragePercentage(satisfiedCount, totalRequired);

        List<AssociateSkillResponse> existingSkillResponses = associateSkills.stream()
            .map(associateSkillService::toResponse)
            .toList();

        SkillAnalysisResponse response = new SkillAnalysisResponse();
        response.setAssociateId(profile.getId());
        response.setAssociateName(profile.getFullName());
        response.setAccountId(accountSummary.id());
        response.setAccountName(accountSummary.accountName());
        response.setTotalRequiredSkills(totalRequired);
        response.setSatisfiedSkillsCount(satisfiedCount);
        response.setWeakSkillsCount(weakCount);
        response.setMissingSkillsCount(missingItems.size());
        response.setCriticalGapsCount(criticalGaps.size());
        response.setSkillCoveragePercentage(coveragePercentage);
        response.setSkills(comparedItems);
        response.setExistingSkills(existingSkillResponses);
        response.setMissingSkills(missingItems);
        response.setCriticalSkillGaps(criticalGaps);
        return response;
    }

    public static String recommendationForGap(int gap) {
        if (gap <= 0) {
            return "Skill requirement satisfied.";
        }
        if (gap == 1) {
            return "Intermediate revision recommended.";
        }
        if (gap == 2) {
            return "Structured practice recommended.";
        }
        return "Beginner-to-advanced learning path recommended.";
    }

    public static double calculateCoveragePercentage(int satisfiedCount, int totalRequired) {
        if (totalRequired <= 0) {
            return 0.0;
        }
        double raw = (satisfiedCount * 100.0) / totalRequired;
        return BigDecimal.valueOf(raw).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private String normalizeSkillKey(String skillName) {
        return skillName == null ? "" : skillName.trim().toLowerCase(Locale.ROOT);
    }
}
