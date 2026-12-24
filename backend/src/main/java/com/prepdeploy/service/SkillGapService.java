package com.prepdeploy.service;

import com.prepdeploy.dto.SkillGapCategory;
import com.prepdeploy.dto.SkillGapItemResponse;
import com.prepdeploy.dto.SkillGapOptionsResponse;
import com.prepdeploy.dto.SkillGapResponse;
import com.prepdeploy.dto.WeakTopicResponse;
import com.prepdeploy.dto.WeakTopicsResponse;
import com.prepdeploy.entity.AssessmentResult;
import com.prepdeploy.entity.AssessmentTopicResult;
import com.prepdeploy.exception.ResourceNotFoundException;
import com.prepdeploy.integration.NamedReference;
import com.prepdeploy.integration.SharedDataGateway;
import com.prepdeploy.integration.SkillLevel;
import com.prepdeploy.repository.AssessmentResultRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Compares the skills an account requires with the skills an associate has. */
@Service
@Transactional(readOnly = true)
public class SkillGapService {

    /** Used when an associate has no record of a required skill. Real levels are 1 to 5. */
    static final int NO_RECORDED_LEVEL = 0;

    private final SharedDataGateway sharedData;
    private final AssessmentResultRepository resultRepository;

    public SkillGapService(SharedDataGateway sharedData, AssessmentResultRepository resultRepository) {
        this.sharedData = sharedData;
        this.resultRepository = resultRepository;
    }

    /** skillGap = requiredLevel - currentLevel. Negative means better than required. */
    public int calculateGap(int requiredLevel, int currentLevel) {
        return requiredLevel - currentLevel;
    }

    public SkillGapCategory categorize(int skillGap) {
        if (skillGap <= 0) {
            return SkillGapCategory.REQUIREMENT_MET;
        }
        return switch (skillGap) {
            case 1 -> SkillGapCategory.INTERMEDIATE_REVISION;
            case 2 -> SkillGapCategory.STRUCTURED_PRACTICE;
            default -> SkillGapCategory.BEGINNER_TO_ADVANCED_PATH;
        };
    }

    public SkillGapResponse analyze(Long associateId, Long accountId) {
        NamedReference associate = findAssociate(associateId);
        NamedReference account = findAccount(accountId);

        Map<String, Integer> currentLevels = sharedData.findAssociateSkills(associateId).stream()
                .collect(Collectors.toMap(skill -> AssessmentScoringService.normalize(skill.skillName()),
                        SkillLevel::level, Math::max));

        // Biggest gap first, because that is where the associate should start.
        List<SkillGapItemResponse> gaps = sharedData.findRequiredSkills(accountId).stream()
                .map(required -> toItem(required, currentLevels))
                .sorted(Comparator.comparingInt(SkillGapItemResponse::skillGap).reversed()
                        .thenComparing(SkillGapItemResponse::skillName))
                .toList();

        int skillsMet = (int) gaps.stream()
                .filter(gap -> gap.category() == SkillGapCategory.REQUIREMENT_MET)
                .count();
        return new SkillGapResponse(associate.id(), associate.name(), account.id(), account.name(),
                gaps.size(), skillsMet, gaps);
    }

    /**
     * Current weak topics in the technologies this account requires (Member 4 contract).
     *
     * <p>Only the newest score of each topic counts. If an associate retakes an assessment and
     * passes a topic, that topic is no longer reported as weak.
     */
    public WeakTopicsResponse getWeakTopics(Long associateId, Long accountId) {
        findAssociate(associateId);
        findAccount(accountId);
        Set<String> requiredTechnologies = sharedData.findRequiredSkills(accountId).stream()
                .map(skill -> AssessmentScoringService.normalize(skill.skillName()))
                .collect(Collectors.toSet());

        Long newestResultId = null;
        Set<String> topicsSeen = new HashSet<>();
        List<WeakTopicResponse> weakTopics = new ArrayList<>();

        // Results arrive newest first, so the first time a topic appears is its newest score.
        for (AssessmentResult result : resultRepository.findAllWithTopicsByAssociateId(associateId)) {
            for (AssessmentTopicResult topic : result.getTopicResults()) {
                if (!requiredTechnologies.contains(AssessmentScoringService.normalize(topic.getTechnology()))) {
                    continue;
                }
                if (newestResultId == null) {
                    newestResultId = result.getId();
                }
                boolean isNewestScore = topicsSeen.add(
                        AssessmentScoringService.topicKey(topic.getTechnology(), topic.getTopic()));
                if (isNewestScore && topic.isWeakTopic()) {
                    weakTopics.add(WeakTopicResponse.from(topic));
                }
            }
        }
        // Lowest score first.
        weakTopics.sort(Comparator.comparing(WeakTopicResponse::scorePercentage)
                .thenComparing(WeakTopicResponse::topic));
        return new WeakTopicsResponse(associateId, newestResultId, weakTopics);
    }

    public SkillGapOptionsResponse getOptions() {
        return new SkillGapOptionsResponse(sharedData.findAllAssociates(), sharedData.findAllAccounts());
    }

    private SkillGapItemResponse toItem(SkillLevel required, Map<String, Integer> currentLevels) {
        int currentLevel = currentLevels.getOrDefault(
                AssessmentScoringService.normalize(required.skillName()), NO_RECORDED_LEVEL);
        int gap = calculateGap(required.level(), currentLevel);
        return new SkillGapItemResponse(required.skillName(), required.level(), currentLevel, gap, categorize(gap));
    }

    private NamedReference findAssociate(Long associateId) {
        return sharedData.findAssociate(associateId)
                .orElseThrow(() -> new ResourceNotFoundException("Associate", associateId));
    }

    private NamedReference findAccount(Long accountId) {
        return sharedData.findAccount(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account", accountId));
    }
}
